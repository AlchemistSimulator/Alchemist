+++
menuPre = ""
title = "Write custom model components"
weight = 1
tags = ["extension", "custom", "action", "condition", "exporter", "extractor", "class loading", "yaml", "kotlin dsl"]
summary = "How to add new actions, conditions, exporters, and other loadable components"
+++

Most of what can be used in a simulation file, written in YAML or with the Kotlin DSL,
is a class implementing an Alchemist interface:
actions, conditions, time distributions, deployments, layers, network models, terminators, monitors, exporters,
extractors, and so on.
Adding a new one takes three steps:

1. find the interface to implement:
   the [YAML reference](/reference/yaml/) states which one is expected for each section of the simulation file;
2. write a **concrete** class implementing it;
3. make sure the class is in the classpath when the simulation is launched.

No registration is needed, and the same class can be used from both YAML and Kotlin.

## Use the component in a simulation

The two following simulations are equivalent.
They configure the same exporter and extractors, first in YAML, then with the Kotlin DSL:

{{< code path="alchemist-loading/src/test/resources/dsl/yml/14-exporters.yml" >}}

{{< code path="alchemist-loading/src/test/resources/dsl/kts/14-exporters.alchemist.kts" >}}

### From YAML

Components are referred to by name, and they are discovered by scanning the classpath.
How names get resolved and how constructor parameters are provided is described in the reference of the
[arbitrary class loading system](/reference/yaml/#arbitrary-class-loading-system).

{{% callout warning "Simple names must be unique" %}}
Classes in `it.unibo.alchemist` and its subpackages can be referred to by their simple name.
If two implementations of the same interface share the same simple name, using it causes a loading failure,
and the qualified name must be used instead.
Classes in any other package must always be referred to by their qualified name.
{{% /callout %}}

### From the Kotlin DSL

In the [Kotlin DSL](/reference/kotlin-dsl/), components are regular Kotlin objects: import the class,
unless its package is among those imported by default, and call its constructor.

Components distributed with Alchemist also have [contextual builders](/reference/kotlin-dsl/#building-components).
In the example above, `moleculeReader(...)` builds a
{{% api package="boundary.extractors" class="MoleculeReader" %}} without explicitly passing the incarnation.

## Start from the closest base class

Implementing the interface directly is rarely the best option, as base classes take care of the shared behavior.
They live in the same package as the default implementations: for instance,
{{% api package="model.actions" %}} for actions,
{{% api package="model.conditions" %}} for conditions,
{{% api package="boundary.exporters" %}} for exporters, and
{{% api package="boundary.extractors" %}} for extractors.

### Actions

Actions that operate on the node hosting them should extend
{{% api package="model.actions" class="AbstractLocalAction" %}},
or one of its more specific subclasses.
For instance, this action changes the concentration of a molecule:

{{< code path="alchemist-implementationbase/src/main/kotlin/it/unibo/alchemist/model/actions/SetLocalMoleculeConcentration.kt" >}}

### Conditions

Conditions that depend on the node hosting them should extend
{{% api package="model.conditions" class="AbstractLocalCondition" %}}.
Conditions are *reactive*: rather than being evaluated on demand,
they derive their validity from the observable state of the model, so that the engine knows when it changes.
For instance, this condition is valid when a molecule has a given concentration:

{{< code path="alchemist-implementationbase/src/main/kotlin/it/unibo/alchemist/model/conditions/MoleculeHasConcentration.kt" >}}

[Reaction Scheduling and Ownership](/explanation/metamodel/reaction-scheduling/) explains how validity affects scheduling.

### Cloning

Actions and conditions must be able to create an equivalent copy of themselves for another reaction,
which happens, for instance, when a node is cloned.
The copy must refer to the *new* reaction and to its host, never to the original ones.

## Contribute a component to Alchemist

* Place the class in the module that already provides what it depends on.
  Components that only rely on the general model belong to `alchemist-implementationbase`,
  those that depend on a specific concentration type belong to the corresponding incarnation.
* Use the same package as the default implementations of the same interface, and a simple name that is not in use.
* Make sure that the build file of the module includes `ksp(alchemist("factories-generator"))` among its dependencies,
  so that the contextual builders for the Kotlin DSL get generated.
  They are created for public, concrete classes with a public constructor that takes at least one entity
  available from the context.
* Include tests that load the component from both a YAML and a Kotlin DSL simulation file.
* Follow the [developer's guide](/howtos/development/contributions/).

+++
menuPre = "<strong>"
title = "Kotlin DSL simulation specification"
menuPost = "</strong>"
weight = 1
summary = "Configure simulations with type-safe Kotlin scripts, as an alternative to YAML."
tags = ["kotlin", "dsl", "kts", "script", "simulations", "specification"]
+++

Simulations can be written as Kotlin scripts, instead of [YAML files](/reference/yaml/).
The two formats build the same simulations out of the same components.
With the Kotlin DSL, types and names are checked when the script is compiled,
and the whole Kotlin language is available: values, functions, conditionals, and loops
replace variables with formulas, anchors, and filters.

Scripts must be stored in files whose name ends in `.alchemist.kts`,
and they are launched [as any other simulation](/reference/cli/).
Their support is provided by the `alchemist-kotlinscript` module, which is included in the complete distribution.

{{% callout warning "Overrides are not supported" %}}
The `--override` option of the command line interface only affects YAML simulations:
it is ignored when launching a Kotlin script.
{{% /callout %}}

## Structure of a script

A script must evaluate to a simulation loader,
hence its last expression is typically a call to one of the following functions
of {{% api package="boundary.kotlindsl" %}}, all requiring an {{% api class="Incarnation" %}}:

* `simulation2D`, for simulations in a bidimensional Euclidean space;
* `simulationOnMap`, for simulations using geographic coordinates;
* `simulation`, for any other type of position.

The following script defines two layers, and a grid of nodes containing a molecule:

{{< code path="alchemist-loading/src/test/resources/dsl/kts/12-layers.alchemist.kts" >}}

The most common packages of Alchemist are imported by default.
Classes from other packages, or whose name clashes with others, must be imported explicitly.

## Equivalence with YAML

| YAML                                                       | Kotlin DSL                                                                      | Available in                  |
|------------------------------------------------------------|---------------------------------------------------------------------------------|-------------------------------|
| [`incarnation`](/reference/yaml/#incarnation)              | parameter of `simulation`, `simulation2D`, and `simulationOnMap`                | script                        |
| [`environment`](/reference/yaml/#environment)              | `environment(...) { }`; in `simulation2D`, `environment { }` is a continuous space | simulation                 |
| [`export`](/reference/yaml/#export)                        | `exportWith(exporter) { }`, with each extractor preceded by `-`                 | simulation                    |
| [`launcher`](/reference/yaml/#launcher)                    | `launcher(...)`                                                                 | simulation                    |
| [`monitors`](/reference/yaml/#monitors)                    | `monitor(...)`                                                                  | simulation                    |
| [`seeds`](/reference/yaml/#seeds)                          | `scenarioSeed(...)` and `simulationSeed(...)`                                   | simulation                    |
| [`variables`](/reference/yaml/#variables)                  | `val name by variable(...)`                                                     | simulation                    |
| [`deployments`](/reference/yaml/#deployments)              | `deployments { }`, with a `deploy(...) { }` for each deployment                 | environment                   |
| [`global-programs`](/reference/yaml/#environmentglobal-programs) | `globalProgram(...) { }`                                                  | environment                   |
| [`layers`](/reference/yaml/#layers)                        | `layer(molecule, ...)`                                                          | environment                   |
| [`network-model`](/reference/yaml/#network-model)          | `networkModel(...)`                                                             | environment                   |
| [`terminate`](/reference/yaml/#terminate)                  | `terminator(...)`                                                               | environment                   |
| [`capabilities`](/reference/yaml/#deploymentcapabilities)  | `capability(...)`                                                               | `deploy`                      |
| [`contents`](/reference/yaml/#deploymentcontents)          | `contents { }`                                                                  | `deploy`                      |
| [`programs`](/reference/yaml/#deploymentprograms)          | `program(...) { }`                                                              | `deploy`                      |
| [`actions`](/reference/yaml/#programactions)               | `action(...)`                                                                   | `program` and `globalProgram` |
| [`conditions`](/reference/yaml/#programconditions)         | `condition(...)`                                                                | `program` and `globalProgram` |

The API documentation of {{% api package="boundary.kotlindsl" %}} describes all the available functions.

## Building components

Where YAML uses `type` and `parameters`, the Kotlin DSL takes objects.
They can be created by calling their constructor, such as `StepLayer(...)`.
For the components distributed with Alchemist, there are also *contextual builders*:
functions named after the class, with a lowercase initial,
that obtain the environment, the incarnation, the random generator, and similar entities from the context.
For instance, `connectWithinDistance(0.5)` and `grid(...)`.

[Custom components](/howtos/extensions/components/) can be used in the same way.

## Nodes

The block following `deploy(...)` is executed once for every deployed node,
and `position` is the position of that node.
There is thus no need for the `in` key: a plain `if` selects the nodes to configure.

### Contents

In a `contents` block:

* `-"molecule"` adds a molecule with the default concentration of the incarnation;
* `"molecule"(concentration)` adds a molecule with the given concentration;
* `concentrationOf(...)` builds a concentration using the incarnation.

### Programs

The first parameter of `program` is a String interpreted by the incarnation,
the second one describes its time distribution.
The latter can be a {{% api class="TimeDistribution" %}}, or any other value, which is interpreted by the incarnation.
Conditions and actions are added in the block that follows.

## Variables

Variables are declared by delegation, and they are named after the property:
`val rate: Double by variable(GeometricVariable(2.0, 0.1, 10.0, 9))` declares a variable named `rate`.
They can be used to run [batches](/howtos/execution/batch/), as those declared in YAML.
Constants and values that depend on other variables need no special support: they are regular Kotlin values.

## Complete example

This simulation uses most of the features described in this page:

{{< code path="alchemist-loading/src/test/resources/dsl/kts/19-performance.alchemist.kts" >}}

This is its equivalent in YAML:

{{< code path="alchemist-loading/src/test/resources/dsl/yml/19-performance.yml" >}}

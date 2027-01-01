+++
menuPre = ""
title = "Write a new incarnation"
weight = 2
tags = ["extension", "custom", "incarnation", "concentration", "molecule"]
summary = "How to add support for a new type of concentration"
+++

A new incarnation is needed when the existing ones do not support the desired type of *concentration*.
What an incarnation is and what it is responsible for is explained in
[the Alchemist meta-model](/explanation/metamodel/#incarnations).
If the concentration type is fine and only the behavior is missing,
[a custom component](/howtos/extensions/components/) is enough.

## Implement the incarnation

Write a class implementing {{% api class="Incarnation" %}}.
The class **must**:

* be concrete, and have a public constructor with no parameters;
* be located in `it.unibo.alchemist` or in one of its subpackages, otherwise it will not be found;
* have a simple name that differs from those of all other incarnations.

The name to be used in the [`incarnation`](/reference/yaml/#incarnation) section of the simulation file is the simple name
of the class without `Incarnation`, and it is case-insensitive:
{{% api package="model.incarnations" class="ProtelisIncarnation" %}} is selected by `incarnation: protelis`.

Actions, conditions, and other components specific to the new incarnation
[are loaded as any other component](/howtos/extensions/components/).

## Contribute an incarnation to Alchemist

1. Create a module named `alchemist-incarnation-<name>`, using the build file of an existing incarnation as a template.
2. Include the module in `settings.gradle.kts`.
   The complete distribution, `alchemist-full`, packages all the included modules, with no further configuration.
3. Test that the incarnation can be loaded and that it can run a simulation.

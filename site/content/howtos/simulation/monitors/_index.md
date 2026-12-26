+++
title = "Monitoring Simulations through Custom Output Monitors"
weight = 5
tags = ["monitors", "simulation monitoring", "output monitors"]
summary = "Create custom monitors to track simulation progression and interact with standard hooks."
+++

In Alchemist, custom monitors provide a flexible way to observe the progression of simulations and respond to standard hooks. To set up a custom monitor, follow the steps below:

1. **Implement the OutputMonitor interface:**
   Create a new class implementing {{% api package="boundary" class="OutputMonitor" %}},
   and override the methods corresponding to the events of interest.
   All of them are optional.
   For instance, this monitor keeps track of whether the simulation has been initialized and whether it has finished:

   {{< code path="alchemist-loading/src/test/kotlin/another/location/SimpleMonitor.kt" >}}

2. **Update the simulation configuration:**
   Add your custom monitor to the simulation configuration file:

   {{< code path="alchemist-loading/src/test/resources/testmonitors.yml" >}}

   When using the [Kotlin DSL](/reference/kotlin-dsl/), call `monitor(SimpleMonitor())` in the simulation block.

[Write custom model components](/howtos/extensions/components/) explains how custom classes are found and loaded.

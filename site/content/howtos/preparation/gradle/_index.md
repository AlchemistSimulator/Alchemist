+++
menuPre = ""
title = "Alchemist via Gradle"
weight = 5
tags = ["gradle", "run", "launch", "example"]
summary = "The recommended way to run the simulator and fetch all the required modules."
+++

We recommend to start by generating a new GitHub repository through the
[Alchemist Primer template repository](https://github.com/AlchemistSimulator/alchemist-primer).

We report here the README.md file contents as reference

{{< details summary="Alchemist Primer README file" >}}
{{% github repo="alchemist-primer" highlight="false" %}}
{{< /details >}}

{{% callout info %}}
Although Alchemist requires Java 11 or above to run,
Gradle users can rely on [any Gradle-compatible Java version](https://docs.gradle.org/current/userguide/compatibility.html)
and leverage the Gradle toolchains to obtain an Alchemist-compatible Java Virtual Machine.
{{% /callout %}}


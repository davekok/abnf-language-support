# ABNF Language Support

[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/37754-abnf-language-support?label=JetBrains%20Marketplace)](https://plugins.jetbrains.com/plugin/37754-abnf-language-support)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/37754-abnf-language-support)](https://plugins.jetbrains.com/plugin/37754-abnf-language-support)

ABNF (RFC 5234, RFC 7405) support for PhpStorm and other JetBrains IDEs, 2023.3 or newer.
Also accepts the `#rule` list extension used in the HTTP specifications.

## Install

Settings | Plugins | gear icon | Install Plugin from Disk, and pick the plugin zip.

## Build

    ./gradlew buildPlugin      # zip in build/distributions
    ./gradlew runIde           # sandbox PhpStorm with the plugin
    ./gradlew verifyPlugin     # check compatibility with recent IDEs

Needs JDK 17 or newer. The first build downloads PhpStorm.

## Behaviour worth knowing

- References resolve within one file, then to the RFC 5234 core rules. Rules that a specification
  imports from another document are therefore shown as undefined (a warning).
- Rule names are case-insensitive.
- Rules must share a starting column and continuation lines must be indented, as RFC 5234 requires.

## License

Copyright (C) 2026 Dave Kok

This program is free software: you can redistribute it and/or modify it under the terms of the
GNU General Public License as published by the Free Software Foundation, either version 3 of the
License, or (at your option) any later version. See [LICENSE](LICENSE) for the full text.

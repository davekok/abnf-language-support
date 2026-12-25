# ABNF Language Support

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

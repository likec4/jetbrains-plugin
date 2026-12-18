<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Changelog

## [Unreleased]

## [1.3.1] - 2026-12-18

### Fixed

- Fix plugin install failure on IDEA 2026.3 (`Cannot resolve likec4.plugin.skills.xml`) by aligning the skills content-module JAR name with the declared module name, closes #125
- Revert incorrect rename of the skills content module to `likec4-plugin.skills`, which conflicted with the composed JAR name

## [1.3.0] - 2026-12-07

### Added

- Bundle the LikeC4 DSL Agent Skill (`likec4-dsl`) for JetBrains AI agents (Claude/Codex/Junie) on IDEA 2026.3+ via optional content module

### Changed

- Migrate to the renamed IntelliJ LSP API (`LspIntegrationProvider` / `LspClientDescriptor`) introduced in 2026.1.4, clearing Marketplace deprecated-API warnings
- Replace scheduled-for-removal `PathEnvironmentVariableUtil.findExecutableInPathOnAnyOS` with a PATH lookup via public helpers
- Raise minimum supported IDE build to 2026.1.4 (`261.26222`)

## [1.2.0] - 2026-06-02

fix: wrap npx in cmd.exe /c on Windows to fix ProcessNotCreatedException by @sc-automation in https://github.com/likec4/jetbrains-plugin/pull/99, closes #98

## [1.1.0] - 2026-04-10

Use standalone @likec4/lsp package for language server by @davydkov in https://github.com/likec4/jetbrains-plugin/pull/86

[Unreleased]: https://github.com/likec4/jetbrains-plugin/compare/1.3.1...HEAD
[1.3.1]: https://github.com/likec4/jetbrains-plugin/compare/1.3.0...1.3.1
[1.3.0]: https://github.com/likec4/jetbrains-plugin/compare/1.2.0...1.3.0
[1.2.0]: https://github.com/likec4/jetbrains-plugin/compare/1.1.0...1.2.0
[1.1.0]: https://github.com/likec4/jetbrains-plugin/commits/1.1.0

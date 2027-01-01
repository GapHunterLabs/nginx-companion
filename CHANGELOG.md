<!-- Keep a Changelog guide -> https://keepachangelog.com -->

# Nginx Companion Changelog

## [Unreleased]

## [0.1.5]

### Added

- **Error reports reach me.** When the IDE shows an error or a freeze that
  comes from this plugin, it can send a report to JetBrains Marketplace,
  where I read it to fix the plugin: from its error dialog, or on its own
  where the IDE's automatic error reporting is on. IntelliJ IDEA 2026.3.2
  turns that on by default until you turn it off. The IDE builds and sends
  the report; the plugin itself still makes no network calls. `PRIVACY.md`
  lists what a report carries.

### Changed

- **The rating prompt no longer keeps file paths.** Its local counter now
  stores one-way fingerprints of the completions it has counted, and it
  deletes the list of file paths that 0.1.3 and 0.1.4 kept in the IDE's
  settings. That list never left your machine.
- New plugin icon.
- `PRIVACY.md` describes the values the plugin keeps in the IDE's local
  settings.

### Fixed

- **An IDE error when another nginx plugin is installed.** This plugin
  named its editor colors `NGINX_VARIABLE`, `NGINX_COMMENT` and so on.
  Those names are shared by the whole IDE, and another nginx plugin uses
  `NGINX_VARIABLE` with another default, so the IDE reported "was already
  registered with the other fallback attribute key". The names now carry
  the name of this plugin.

## [0.1.4]

### Fixed

- Review/star CTA now links to this plugin's own Marketplace
  reviews page instead of the vendor's generic plugin list.

## [0.1.3]

### Added

- Review/star CTA: after 15 distinct real nginx directives are actually
  accepted from the completion popup (not merely shown in the list), a
  one-time notification asks whether to rate the plugin on Marketplace,
  with a permanent "Don't ask again" option.

## [0.1.2]

### Fixed

- Syntax highlighting never rendered in the editor: the bundled
  TextMate plugin's own `FileType` also implements
  `FileTypeIdentifiableByVirtualFile` (the platform's highest-priority
  file-type resolution tier) and, being bundled, registered before this
  plugin — winning the resolution race every time for `.conf` files.
  `NginxFileType` now also implements
  `FileTypeIdentifiableByVirtualFile` with `order="first"` in its
  `plugin.xml` registration, so it wins the race deterministically. Real
  syntax coloring now renders for the first time.

## [0.1.1]

### Added

- Gap Hunter Labs brand icon (`pluginIcon.svg` / `pluginIcon_dark.svg`).

## [0.1.0]

### Added

- Syntax highlighting for nginx config: comments, strings, `$variables`,
  braces, and known directives (colored as keywords), backed by a
  hand-rolled lexer — no grammar library needed for a syntax this small.
- Directive-name completion from the real, official nginx directive
  catalog (940 directives, 94 modules, sourced from nginx.org's own
  documentation index).
- Content-based file detection: the plugin only treats a `.conf` file (or
  `nginx.conf`, `mime.types`, etc.) as nginx config when its content
  actually looks like one. It never claims every `.conf` file on disk.

[Unreleased]: https://github.com/GapHunterLabs/nginx-companion/compare/0.1.5...HEAD
[0.1.5]: https://github.com/GapHunterLabs/nginx-companion/compare/0.1.4...0.1.5
[0.1.4]: https://github.com/GapHunterLabs/nginx-companion/compare/0.1.3...0.1.4
[0.1.3]: https://github.com/GapHunterLabs/nginx-companion/compare/0.1.2...0.1.3
[0.1.2]: https://github.com/GapHunterLabs/nginx-companion/compare/0.1.1...0.1.2
[0.1.1]: https://github.com/GapHunterLabs/nginx-companion/compare/0.1.0...0.1.1
[0.1.0]: https://github.com/GapHunterLabs/nginx-companion/commits/0.1.0

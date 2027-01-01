# Nginx Companion

Syntax highlighting and directive completion for nginx config files, in
IntelliJ IDEA and the other JetBrains IDEs. Free, with no account and no
telemetry.

![Nginx Companion: nginx config highlighting and directive completion](docs/media/hero.gif)

On its own: [Directive completion](docs/media/01-completion.gif)

## Why it exists

An nginx config is easy to get wrong and hard to read as plain text: one
misspelled directive stops the server from starting. I wanted the
directives colored and completed in the IDE I already have open, without
taking over the other `.conf` files of a project.

## How it works

- **Detection by content, not by extension.** `.conf` is used by Apache,
  Redis, systemd, and dozens of other tools. Nine file names that nginx
  ships with, such as `nginx.conf` and `mime.types`, are always read as
  nginx. Any other file has to look like it: braces, semicolons and at
  least two nginx directives, and none of Apache's markers, such as
  `<VirtualHost>`. It never claims every `.conf` file on disk.
- **A hand-rolled lexer, not a grammar library.** nginx's syntax is small
  and stable: comments, quoted strings, `$variables`, braces, semicolons,
  and bare words. A manual scanner is simpler and lighter than pulling in
  a parser-generator dependency for a grammar this size.
- **Completion from the real directive catalog**, not a hand-picked
  shortlist: 940 directives across 94 modules, parsed from nginx.org's own
  documentation index, so suggestions are directives that actually exist.
- **No network calls and no analytics from the plugin.** It asks for a rating
  once, after 15 accepted completions, with a permanent "Don't ask again".

## Usage

Open any file that looks like an nginx config (`nginx.conf`, files under
`sites-available/`/`conf.d/`, etc.) and directive names get highlighted
and auto-completed automatically. No configuration needed.

## Support

- **Bugs and feature requests:** [GitHub Issues](https://github.com/GapHunterLabs/nginx-companion/issues)
- **Questions, or custom rules for a team's codebase:** **contact@gaphunterlabs.com**
- **Security vulnerabilities:** report privately as described in [SECURITY.md](SECURITY.md), not in a public issue.
- **Privacy and network behavior:** [PRIVACY.md](PRIVACY.md)

## Development

```
./gradlew test           # unit tests
./gradlew buildPlugin    # generates build/distributions/*.zip
./gradlew verifyPlugin   # checks compatibility against real IDEs
```

## Support this project

If this tool saved you time, a star on GitHub helps other developers find it: https://github.com/GapHunterLabs/nginx-companion

If you want to help keep it free and maintained, you can buy me a coffee:

[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-ffdd00?style=flat&logo=buy-me-a-coffee&logoColor=black)](https://www.buymeacoffee.com/gaphunterl1)

## License

Apache-2.0. See `LICENSE`.

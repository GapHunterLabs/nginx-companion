# Privacy Policy: Nginx Companion

**Effective date:** 2027-01-01

Nginx Companion is a Gap Hunter Labs plugin for IntelliJ Platform IDEs.
This policy is short because the plugin's design makes it short: there
is nothing to disclose beyond what's below.

## What this plugin collects

**The plugin itself collects and sends nothing.** Nginx Companion has no
telemetry of its own: it doesn't collect, transmit, or sell source code, file
contents, usage analytics, or personally identifiable information. The plugin
sends no crash reports itself; the IDE can, through the error reporter this
plugin registers, as described under Error reports.

## What it keeps on your machine

To decide when to show its one-time rating prompt, the plugin keeps two values
in the IDE's own settings on your computer: whether you have answered the
prompt, and a list of up to 500 accepted completions it has already counted.
Each entry in that list is a one-way fingerprint that cannot be turned back
into a path. Versions 0.1.3 and 0.1.4 kept the file path, the position and the
directive of each completion instead. Since 0.1.5 the plugin deletes that
older list the first time it counts a completion, whether or not you have
answered the prompt. None of this is ever sent anywhere.

## Error reports

Nginx Companion registers the IDE's standard JetBrains Marketplace error
reporter. The plugin itself sends nothing. When the IDE attributes an exception
or a UI freeze to this plugin, the IDE can send a report to JetBrains
Marketplace, where I can read it:

- It is sent when you choose to send it from the IDE's error dialog.
- IDE versions with automatic error reporting also send it on their own,
  without the dialog. In IntelliJ IDEA 2026.3.2 automatic error reporting is
  on by default until you turn it off, and this plugin's reports take that
  path because the plugin registers this reporter. IntelliJ IDEA 2024.3 and
  2025.2 have no automatic error reporting. I checked those three versions of
  IntelliJ IDEA; the versions between them, other JetBrains IDEs, or a later
  change of the default by JetBrains may behave differently.
- The IDE builds the report. It carries:
  - the error message and stack trace (for a freeze, the thread dumps the IDE
    attaches);
  - the IDE's name, version and build, its update channel, and the builds you
    chose to skip;
  - the Java version and vendor, and the operating system: its name, plus its
    version and CPU architecture in 2025.2 and 2026.3.2, and the CPU count in
    2026.3.2;
  - this plugin's id, name and version, and the last IDE action you ran;
  - an identifier of your IDE installation;
  - in 2026.3.2, the IDs of the plugins you installed that the IDE doesn't
    bundle (the ones it treats as safe to report), and whether the report was
    sent automatically;
  - any attachment you tick in the dialog, which can hold the full text of a
    file you have open;
  - anything you write in the dialog.
- When IntelliJ IDEA 2026.3.2 sends a report on its own, a stable build leaves
  attachments out, except those of a freeze; an EAP build doesn't.
- It doesn't carry your JetBrains Account: the login it sends is a fixed
  anonymous one, and the IDE adds the account's e-mail only when it is a
  @jetbrains.com address.
- It is handled under JetBrains' privacy policy and the JetBrains Marketplace
  terms. I use these reports only to fix the plugin.

## Network access

**None from the plugin.** Nginx Companion makes zero network calls. Everything
it does runs inside your IDE, against the code already open in your editor,
and the plugin itself sends none of it anywhere.

An error report, when the IDE sends one, is the one way part of it can leave
your machine: the stack trace or thread dump can include file paths, an error
message can include a fragment of the text the IDE was working on, and an
attachment can take the text of a file you have open. That comes from the
IDE's error report, not from telemetry of the plugin.

## Third parties

The plugin itself uses no third-party service: no third-party SDKs, no
analytics libraries, no ad networks, no external dependencies that phone
home.

Error reports are separate: the IDE, not the plugin, sends them to JetBrains
Marketplace, and JetBrains handles them under its privacy policy (see Error
reports).

## Changes to this policy

If this ever changes, this file will be updated and the change will be
noted in the plugin's `CHANGELOG.md`.

## Contact

Questions about this policy: **contact@gaphunterlabs.com**

# Privacy Policy: Nginx Companion

**Effective date:** 2027-01-01

Nginx Companion is a Gap Hunter Labs plugin for IntelliJ Platform IDEs.
This policy is short because the plugin's design makes it short: there
is nothing to disclose beyond what's below.

## What this plugin collects

**Nothing.** Nginx Companion does not collect, transmit, or sell
any data: no source code, no file contents, no usage analytics, no
telemetry, no crash reports, no personally identifiable information.

## What it keeps on your machine

To decide when to show its one-time rating prompt, the plugin keeps two values
in the IDE's own settings on your computer: whether you have answered the
prompt, and a list of up to 500 accepted completions it has already counted.
Each entry in that list is a one-way fingerprint that cannot be turned back
into a path. Versions 0.1.3 and 0.1.4 kept the file path, the position and the
directive of each completion instead. Since 0.1.5 the plugin deletes that
older list the first time it counts a completion, whether or not you have
answered the prompt. None of this is ever sent anywhere.

## Network access

**None.** Nginx Companion makes zero network calls during normal
operation. Every check, detection, and analysis it performs runs
entirely in-process, inside your IDE, against the code already open in
your editor. Nothing you write, open, or edit is ever sent anywhere.

## Third parties

None. Nginx Companion has no third-party SDKs, no analytics libraries,
no ad networks, no external dependencies that phone home.

## Changes to this policy

If this ever changes, this file will be updated and the change will be
noted in the plugin's `CHANGELOG.md`.

## Contact

Questions about this policy: **contact@gaphunterlabs.com**

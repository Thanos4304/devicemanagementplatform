# Source export notes

This is a private, cleaned source snapshot suitable for local review and a private repository (subject to applicable course policies). It is not a public-release clearance.

## Excluded

- Original .git directory, remotes, hooks and commit history, including private university server details.
- Course grading code and associated Gradle tasks.
- Unrelated lecture-code checkout and its history.
- Gradle caches, IDE metadata, build outputs, compiled classes, test HTML/XML, raw logs and runtime lock/message data.
- Machine-specific Gradle properties and unused hubConfig.json.
- No binary executables, dependency archives, credentials or key files were copied.

## Source adjustments

- Normalized duplicate-name suffixes and application.properties.txt introduced by the archive transfer.
- Removed instructor grader tasks from build.gradle; added settings.gradle to name the project.
- Configured both HTTP listeners for loopback-only local demos and made the simulator's default broker port explicit.
- Added .gitignore, architecture/run documentation, and attribution notice. No blanket license added.
- Preserved existing source notices and application behavior, except the disclosed listener restriction.
- Preserved the original uploaded archive unchanged.

A pattern-based scan of the retained application source and config did not identify hard-coded credentials, access tokens, private-key material, or nonlocal broker endpoints. This is not a comprehensive security audit. Dependencies, runtime behavior and authorization have not been verified. Archived test results predate this export; no fresh Gradle test run was possible in the review environment.

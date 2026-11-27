# Agent Instructions

You must always follow the best practices outlined in this document. If there is a valid reason why you cannot follow one of these practices, you must inform the user and document the reasons.

Before beginning any task, make sure you review the documentation (`docs/dev/`, `README.md`, `HELP.md`), the existing tests to understand the project, and the task runner (Gradle) to understand what dev tools are available and how to use them. You must review code related to your request to understand preferred style: for example, you must review other tests before writing a new test suite, or review existing routers before creating a new one.

This application consists of a server and a web client. The web client is located in `src/main/resources/static` and the server in `src/main/java/edu/emmanuel/groupset`.

## Important Commands

### Development Environment Setup

Uses Java 25, preferably on the Temurin JDK. 

### File Operations

```bash
git mv old_path new_path # ALWAYS use git mv for moving or renaming files, never use mv or file manipulation tools
```

**CRITICAL**: When moving or renaming files in a git repository, you MUST use `git mv` instead of regular `mv` or file manipulation tools. This ensures git properly tracks file history and prevents issues with version control. The only exception to this is if you are moving files which are not tracked in git, as in that case `git mv` will have no effect.

### Testing and Validation

```bash
./gradlew test # Run all tests
```

For full testing conventions, fixture patterns, and database test strategies, see the `python-testing` skill.

### Code Quality Checks

```bash
./gradlew check # Runs all checks and tests
```

### Packaging

```bash
./gradlew bootJar # Build package distribution
```

## Best Practices

### General

- Assume the version of Java is 25
- For complex code, always consider using third-party libraries instead of writing new code that has to be maintained.
- Prefer using Spring frameworks instead of non-Spring third-party libraries.

### Security

- Always write secure code.
- Never hardcode sensitive data.
- Do not log sensitive data.
- All user input must be validated.
- Never roll your own cryptography system.

### Production Ready

- All generated code must be production ready.
- There must be no stubs "for production".
- There must not be any non-production logic branches in the main code package itself.
- Any code or package differences between Development and Production must be avoided unless absolutely necessary.

### Commenting

- Comments must improve code readability and understandability.
- Comments must not simply exist for the sake of existing.
- Examples of good comments include unclear function names/parameters, decisions about settings or function choices, logic descriptions, variable definitions, security risks, edge cases, and advice for developers refactoring or expanding code.
- Comments must be concise, accurate, and add value to the codebase.
- See the `java-docs` skill.

### Files

- Filenames must always be lowercase for better compatibility with case-insensitive filesystems.
- This includes documentation files, except standard files (like `README.md`, `LICENSE`, etc.).
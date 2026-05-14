# subgrup-prop32.2

Minimal Java project for the PROP course. This README explains how to compile, run and test the project, and where to find generated artifacts and documentation.

## Requirements
- Java 11 (OpenJDK or Oracle)
- Gradle wrapper included (`./gradlew`)
- Doxygen (optional, to generate API documentation)

## Quick start

1. Compile automatically
With doxygen:
```bash
chmod +x compile.sh
./compile.sh
```

Without doxygen:
```bash
chmod +x compileNoDocs.sh
./compile.sh
```

(If you get a permission error, run `chmod +x compile.sh` first.)

2. Run the application
GUI mode:
```bash
chmod +x run.sh
./run.sh
```

Terminal mode:
```bash
./run.sh terminal
```

3. Test all drivers automatically
```bash
chmod +x test.sh
./test.sh
```

2. **Run the application:**
	```bash
	./run.sh
	```
	(If you get a permission error, run `chmod +x run.sh` first.)

3. **Run all driver tests automatically:**
	```bash
	./test.sh
	```
	(If you get a permission error, run `chmod +x test.sh` first.)

	> **Note:** To run the tests, you may need to delete the `surveys` and/or `persons` folders inside the `data` directory if you encounter issues. This ensures a clean test environment.

### Run driver classes manually

To run a specific driver class from the compiled EXE output, use the corresponding shell script in the EXE directory. Replace `<DriverName>` with the class name (capitalized) in the drivers package.

```bash
# Example: run driver class DriverDomainGeneral.sh
cd EXE/DriverDomainGeneral/
./DriverDomainGeneral.sh
```

3. Use Gradle (recommended)
- Run application in development environment:
```bash
./gradlew run
```
- Run unit tests:
```bash
./gradlew test
```
- Build project JAR (project classes only, no dependencies):
```bash
./gradlew jar
```
- Create distributable archive (zip/tar with dependencies and runnable layout):
```bash
./gradlew assembleDist
```
- Clean build artifacts:
```bash
./gradlew clean
```

## Documentation (Doxygen)
Generate HTML docs:
```bash
doxygen doxygen/Doxyfile
```
Output will be under `DOCS/html/` — open `DOCS/html/index.html`.

## Tests and reports
- Test reports: `build/reports/tests/test/index.html`
- Driver tests: Run `./test.sh` to execute all driver tests automatically

## Troubleshooting
- Class not found / NoClassDefFoundError: ensure `FONTS/lib/*` is on the classpath or use the Gradle run/task.
- Gradle dependency issues: refresh dependencies
```bash
./gradlew --refresh-dependencies
```
- Run a produced JAR (if executable):
```bash
java -jar build/libs/<project-name>-<version>.jar
```

## Contributing
- Create a feature branch: `git checkout -b feat/description`
- Commit small, descriptive changes.
- Add or update tests for new features.
- Open a pull/merge request for review.

## Author and license
- Author: Victor
- Add a LICENSE file (e.g. MIT) if you want to declare a license.

More information:
- Gradle application plugin: https://docs.gradle.org/current/userguide/application_plugin.html

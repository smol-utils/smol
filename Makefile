# smol Makefile
# ---------------------------
# This Makefile is intentionally minimal.
# It wraps sbt commands so developers can type `make dev`, `make test`, etc.
# The `help` target auto-generates a list of available commands.

.DEFAULT_GOAL := help

## help: Show available commands with descriptions
help:
	@echo "Available targets:"
	@grep -E '^## [a-zA-Z0-9_.-]+:' $(MAKEFILE_LIST) \
	  | sed 's/^## \([^:]*\): \(.*\)/\1:\2/' \
	  | sort \
	  | awk -F':' 'BEGIN { max=0 } { if (length($$1)>max) max=length($$1) } { lines[NR]=$$0 } END { for (i=1; i<=NR; i++) { split(lines[i], parts, ":"); printf "  %-"max+2"s %s\n", parts[1]":", parts[2] } }'

## dev: Run the smol app via sbt (development server)
dev:
	sbt run

## serve: Start smol server (use PORT=8080 DIR=dist HOST=0.0.0.0 to customize)
serve:
	sbt "runMain smol.runServer $(if $(PORT),--port $(PORT)) $(if $(DIR),--dir $(DIR)) $(if $(HOST),--host $(HOST)) $(if $(filter yes,$(NOLOG)),--no-log)"

## test: Run Scala tests
test:
	sbt test

## watch: Continuous test run for fast feedback
watch:
	sbt ~testQuick

## ci: Local CI check (format + test)
ci:
	sbt scalafmtCheckAll test

## format: Format Scala sources using scalafmt
format:
	sbt scalafmtAll

## lint: Check that Scala sources are properly formatted
lint:
	sbt scalafmtCheckAll

## demo: Generate demo HTML/CSS/JS into ./out (optional)
demo:
	sbt generateDemo

## clean: Remove build artifacts and ./out directory
clean:
	sbt clean
	rm -rf out
	

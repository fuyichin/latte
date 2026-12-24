# source code get from https://github.com/squawk-mirror/squawk
# Makefile for building the Squawk VM (replaces the build.jar-based scripts).
#
# Original build commands:
#   java -jar build.jar
#   java -jar build.jar -prod -o2 -mac rom cldc translator
#
# This Makefile avoids invoking build.jar / build-commands.jar directly.
# It compiles the builder from source and runs the builder main class with an
# explicit classpath so the build steps are visible here.
#
# Notes:
# - Requires a JDK (javac/java/jar). JAVA_HOME is auto-detected if not set.
# - The builder sources themselves depend on retroweaver and the javac API jar
#   bundled in this repo (see BUILDER_CP); those are existing tool dependencies.
# - Efficiency is not a goal; readability is.

# ---- configuration ---------------------------------------------------------

# Allow: make JAVA_HOME=/path/to/jdk
JAVA_HOME ?= $(shell dirname $$(dirname $$(readlink -f $$(which java))))

JAVAC := $(JAVA_HOME)/bin/javac
JAVA  := $(JAVA_HOME)/bin/java

# Builder source/build locations
BUILDER_SRC      := builder/src
BUILDER_CLASSES  := builder/classes

# Classpath for compiling/running the builder.
# Mirrors builder/bld.sh: builder code + retroweaver + OpenJDK javac API.
# (These jars already exist in the repo; the builder source depends on them.)
BUILDER_CP := $(BUILDER_CLASSES):tools/retroweaver-all-squawk.jar:vm2c/lib/openjdk-javac-6-b12.jar

# Builder command (runs com.sun.squawk.builder.Build main class directly)
BUILDER := $(JAVA) -cp $(BUILDER_CP) com.sun.squawk.builder.Build

# Options for the requested "production ROM" build
ROM_FLAGS := -prod -o2 -mac

# Default target: build everything needed and produce the ./squawk executable.
.PHONY: all
all: squawk

# ---- builder ---------------------------------------------------------------
# Compiles the Java-based build system from source (replaces `builder/bld.sh`
# / `java -jar build.jar` bootstrap). No jar is produced; classes are used.

.PHONY: builder
builder: $(BUILDER_CLASSES)/.built

$(BUILDER_CLASSES)/.built:
	@echo "==> Building the Squawk builder (from source)..."
	rm -rf $(BUILDER_CLASSES)
	mkdir -p $(BUILDER_CLASSES)
	# Compile launcher classes (small bootstrap set)
	$(JAVAC) -target 1.5 -source 1.5 -d $(BUILDER_CLASSES) -g \
		$(BUILDER_SRC)/com/sun/squawk/builder/launcher/*.java
	# Unpack retroweaver classes into builder classes (as bld.sh does)
	cd $(BUILDER_CLASSES) && $(JAR) xf ../../tools/retroweaver-all-squawk.jar
	# Compile the full builder (commands, targets, ccompiler support, etc.)
	cd builder && $(JAVAC) -cp classes:../vm2c/lib/openjdk-javac-6-b12.jar \
		-target 1.5 -source 1.5 -d classes -g \
		$$(find src -name '*.java')
	touch $(BUILDER_CLASSES)/.built
	@echo "==> Builder ready."

# ---- build targets ---------------------------------------------------------
# These targets invoke the builder main class directly (no build.jar).
# They are split up so the build structure is visible.

# Compile the CLDC Java classes (Squawk core class library).
.PHONY: cldc
cldc: builder
	@echo "==> Compiling CLDC..."
	$(BUILDER) cldc

# Compile the translator (Java bytecode -> Squawk suite translator).
.PHONY: translator
translator: builder
	@echo "==> Compiling translator..."
	$(BUILDER) translator

# Build the bootstrap ROM suite and the native Squawk executable.
# Equivalent to: java -jar build.jar -prod -o2 -mac rom cldc translator
#   -prod : production build
#   -o2   : optimize for speed
#   -mac  : macroized interpreter (faster)
#   rom   : generate bootstrap suite + compile/link the VM
#   cldc translator : modules included in the bootstrap suite
.PHONY: rom
rom: builder
	@echo "==> Building ROM + native squawk executable (flags: $(ROM_FLAGS))..."
	$(BUILDER) $(ROM_FLAGS) rom cldc translator

# The squawk executable produced by the ROM build.
# Step 1 matches: java -jar build.jar
# Step 2 matches: java -jar build.jar -prod -o2 -mac rom cldc translator
.PHONY: squawk
squawk: builder
	@echo "==> Building squawk (default build + production ROM)..."
	# Step 1: build all default targets (same as `java -jar build.jar`)
	$(BUILDER)
	# Step 2: build production ROM with translator (same as the original command)
	$(BUILDER) $(ROM_FLAGS) rom cldc translator
	@echo "==> Done. Executable: ./squawk"

# ---- convenience / maintenance ---------------------------------------------

# Show builder help (lists available commands/targets).
.PHONY: help-builder
help-builder: builder
	$(BUILDER) -h

# Clean builder classes.
.PHONY: clean-builder
clean-builder:
	rm -rf $(BUILDER_CLASSES)

# Clean build outputs using the builder's own clean command, then builder classes.
# (Builds the builder first only if needed, so the clean command is available.)
.PHONY: clean
clean: builder
	-$(BUILDER) clean
	rm -rf $(BUILDER_CLASSES)

# Print resolved tool paths (useful for debugging the environment).
.PHONY: info
info:
	@echo "JAVA_HOME = $(JAVA_HOME)"
	@echo "JAVAC     = $(JAVAC)"
	@echo "JAVA      = $(JAVA)"
	@echo "BUILDER_CP= $(BUILDER_CP)"
	@echo "ROM_FLAGS = $(ROM_FLAGS)"

# =============================================================================
# Makefile for the Squawk VM (replaces the build.jar-based build)
# =============================================================================
#
# Run from the squawk/ directory:
#
#     make
#
# This is equivalent to the two original commands:
#
#     java -jar build.jar
#     java -jar build.jar -prod -o2 -mac rom cldc translator
#
# and produces ./squawk.
#
# Why the builder source is compiled here:
#   Squawk's build is not just javac + gcc. It uses a custom Java preprocessor
#   (/*if[FLAG]*/ etc.), source generators, CLDC bytecode preverification, a
#   bootstrap ROM suite generator (Romizer), a Java-to-C translator (vm2c), and
#   a C macroizer. Those tools are Java programs under builder/src, romizer/src
#   and vm2c/src. This Makefile compiles them from source instead of running the
#   opaque build.jar / build-commands.jar, and spells out every stage below.
#   Builder flags:
#     -fork   runs each stage in its own JVM (keeps classpaths isolated)
#     -info   prints every javac / preverify / java / gcc command it executes,
#             so no step is hidden
#     -nodeps Make declares the dependency order; the builder does not
#
# Jar dependencies that are genuinely necessary (no source in this tree):
#   tools/retroweaver-all-squawk.jar   bytecode weaver used by the builder
#   vm2c/lib/openjdk-javac-6-b12.jar   javac 6 internals used by vm2c
#   $(JAVA_HOME)/lib/tools.jar         JDK 8 compiler tools
#   build.jar and build-commands.jar are NOT used at all.
#
# Small JDK 8 / GCC compatibility fixes applied to the original sources:
#   - MakeAPI.java and ToDoTaglet.java use com.sun.javadoc (removed in JDK 8);
#     they are only needed by optional javadoc commands, so they are excluded
#     and builder/java8-stubs/.../MakeAPI.java is compiled instead.
#   - GccCompiler.java: dropped Solaris-era -lnsl on Linux.
#   - debugger-proxy/.../SDP.java: removed a catch of SocketException that
#     Java 8 rejects as unreachable.
#   - vmcore/src/vm/io_native.h and vmcore/src/vm/cio.c: fixed two C declarations
#     that newer GCC versions reject (or warn about).
# =============================================================================

# ---- tool chain -------------------------------------------------------------

# Override with: make JAVA_HOME=/path/to/jdk8
JAVA_HOME ?= $(shell dirname $$(dirname $$(readlink -f $$(which java))))
JAVAC     := $(JAVA_HOME)/bin/javac
JAVA      := $(JAVA_HOME)/bin/java
TOOLS_JAR := $(JAVA_HOME)/lib/tools.jar

ifeq ($(wildcard $(TOOLS_JAR)),)
$(error JDK 8 is required (missing $(TOOLS_JAR)); set JAVA_HOME to a JDK 8 installation)
endif

BUILDER_SRC     := builder/src
BUILDER_CLASSES := builder/classes
BUILDER_STUB    := builder/java8-stubs/com/sun/squawk/builder/commands/MakeAPI.java

BUILDER_SOURCES := $(shell find $(BUILDER_SRC) -name '*.java' \
                    ! -name 'MakeAPI.java' ! -name 'ToDoTaglet.java')

# tools.jar comes before openjdk-javac-6-b12.jar so that the builder's Java
# compiler is JDK 8's javac (the javac 6 jar is only needed by vm2c).
BUILDER_CP := $(BUILDER_CLASSES):tools/retroweaver-all-squawk.jar:$(TOOLS_JAR):vm2c/lib/openjdk-javac-6-b12.jar

BUILDER := $(JAVA) -cp $(BUILDER_CP) com.sun.squawk.builder.Build -fork -info -nodeps

# ROM / native VM build flags (override with e.g. make ROM_FLAGS="-prod -o2 -mac -64")
ROM_FLAGS ?= -prod -o2 -mac

.PHONY: all squawk builder prepare rom clean info help

all: squawk

# ---- stage 0: compile Squawk's build tools from Java source ------------------

builder: $(BUILDER_CLASSES)/.built

$(BUILDER_CLASSES)/.built: $(BUILDER_STUB) $(BUILDER_SOURCES)
	@echo "==> Compiling the Squawk builder sources..."
	mkdir -p $(BUILDER_CLASSES)
	$(JAVAC) -nowarn -source 1.5 -target 1.5 -cp $(BUILDER_CP) \
		-d $(BUILDER_CLASSES) $(BUILDER_SOURCES) $(BUILDER_STUB)
	touch $@

# ---- stage 1: generate sources and copy vendored phoneME classes ------------
# Each target below runs exactly one builder command; dependencies are declared
# in Make so the order is visible here.

.PHONY: copyphoneme OPC OperandStackEffect Mnemonics Verifier SwitchDotC \
        cldc-native-declarations cldc-native-declarations-gen

# Copy the phoneME CLDC/MIDP sources into cldc/phoneme and imp/phoneme
copyphoneme: builder
	$(BUILDER) copyphoneme

# Generate cldc/src/com/sun/squawk/vm/OPC.java
OPC: builder
	$(BUILDER) OPC

# Generate translator bytecode tables and verifier
OperandStackEffect: builder
	$(BUILDER) OperandStackEffect

Mnemonics: builder
	$(BUILDER) Mnemonics

Verifier: builder
	$(BUILDER) Verifier

# Generate vmcore/src/vm/switch.c.spp
SwitchDotC: builder
	$(BUILDER) SwitchDotC

# Compile Java declarations of native functions, then (optionally) generate JNA glue
cldc-native-declarations: builder
	$(BUILDER) cldc-native-declarations

cldc-native-declarations-gen: cldc-native-declarations
	$(BUILDER) cldc-native-declarations-gen

# ---- stage 2: compile the Java modules --------------------------------------
# Dependencies mirror the */builder.properties files.

.PHONY: cldc debugger translator hosted-support squawk.jar romizer \
        debugger-proxy imp javatest-device mapper ssl vm2c

# CLDC core class library: preprocess -> javac -> retroweave/preverify
cldc: copyphoneme OPC cldc-native-declarations-gen
	$(BUILDER) cldc

debugger: cldc
	$(BUILDER) debugger

translator: cldc OperandStackEffect Mnemonics Verifier
	$(BUILDER) translator

# hosted-support triggers the build of squawk.jar (classes embedded in the VM)
hosted-support: cldc translator
	$(BUILDER) hosted-support

squawk.jar: hosted-support
	$(BUILDER) squawk.jar

romizer: hosted-support cldc translator
	$(BUILDER) romizer

debugger-proxy: romizer cldc translator hosted-support debugger
	$(BUILDER) debugger-proxy

imp: cldc
	$(BUILDER) imp

javatest-device: cldc
	$(BUILDER) javatest-device

mapper: cldc translator hosted-support
	$(BUILDER) mapper

ssl: cldc imp
	$(BUILDER) ssl

vm2c: cldc
	$(BUILDER) vm2c

# All Java tools/modules needed before building the ROM image
prepare: debugger debugger-proxy imp javatest-device mapper ssl vm2c \
         SwitchDotC squawk.jar romizer

# ---- stage 3: bootstrap ROM suite + native squawk executable ----------------
# Equivalent to: java -jar build.jar -prod -o2 -mac rom cldc translator
# With -info, every underlying command is printed:
#   Romizer (builds squawk.suite, rom.h, buildflags.h)
#   vm2c    (translates Java VM core to vm2c.c.spp)
#   spp / macroizer (preprocesses *.spp into C sources)
#   gcc     (compiles fp/*.c, util/sha.c, squawk.c and links ./squawk)
#   jar     (rebuilds squawk.jar)

rom: prepare
	$(BUILDER) $(ROM_FLAGS) rom cldc translator

squawk: rom
	@echo "==> Built ./squawk (run ./squawk -version to check)"

# ---- maintenance ------------------------------------------------------------

clean: builder
	-$(BUILDER) clean
	rm -rf $(BUILDER_CLASSES) squawk

info:
	@echo "JAVA_HOME = $(JAVA_HOME)"
	@echo "JAVAC     = $(JAVAC)"
	@echo "TOOLS_JAR = $(TOOLS_JAR)"
	@echo "BUILDER_CP= $(BUILDER_CP)"
	@echo "ROM_FLAGS = $(ROM_FLAGS)"

help:
	@echo "Targets: all (default), squawk, rom, prepare, builder,"
	@echo "         copyphoneme, OPC, OperandStackEffect, Mnemonics,"
	@echo "         Verifier, SwitchDotC, cldc-native-declarations,"
	@echo "         cldc-native-declarations-gen, cldc, debugger,"
	@echo "         translator, hosted-support, squawk.jar, romizer,"
	@echo "         debugger-proxy, imp, javatest-device, mapper, ssl,"
	@echo "         vm2c, clean, info, help"
	@echo "Override ROM_FLAGS (default: $(ROM_FLAGS)) or JAVA_HOME on the command line."

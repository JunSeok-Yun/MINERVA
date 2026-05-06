--
-- PostgreSQL database dump
--

\restrict fUeJbO0TiTlnKYh2hOxcHAwafQDONlvWxG8evocfjWhsr4TSCvR0UopZPiwutbO

-- Dumped from database version 18.0 (Debian 18.0-1.pgdg13+3)
-- Dumped by pg_dump version 18.0

-- Started on 2025-11-25 10:01:48

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- TOC entry 219 (class 1259 OID 16385)
-- Name: assignment_problem_code; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.assignment_problem_code (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    content text NOT NULL,
    file_path character varying(500) NOT NULL,
    language character varying(255),
    problem_id bigint NOT NULL,
    project_type character varying(50) NOT NULL,
    version integer NOT NULL
);


ALTER TABLE public.assignment_problem_code OWNER TO dumva;

--
-- TOC entry 220 (class 1259 OID 16400)
-- Name: code_review_answers; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.code_review_answers (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    answer text NOT NULL,
    answer_number integer NOT NULL,
    end_line integer NOT NULL,
    is_core boolean NOT NULL,
    problem_id bigint NOT NULL,
    start_line integer NOT NULL,
    version integer NOT NULL
);


ALTER TABLE public.code_review_answers OWNER TO dumva;

--
-- TOC entry 221 (class 1259 OID 16417)
-- Name: code_review_problem; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.code_review_problem (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    content text NOT NULL,
    correct_count integer NOT NULL,
    language character varying(255) NOT NULL,
    problem_id bigint NOT NULL,
    version integer NOT NULL
);


ALTER TABLE public.code_review_problem OWNER TO dumva;

--
-- TOC entry 222 (class 1259 OID 16432)
-- Name: debugging_problem_code; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.debugging_problem_code (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    content text NOT NULL,
    file_path character varying(500) NOT NULL,
    language character varying(255),
    problem_id bigint NOT NULL,
    project_type character varying(50) NOT NULL,
    version integer NOT NULL
);


ALTER TABLE public.debugging_problem_code OWNER TO dumva;

--
-- TOC entry 223 (class 1259 OID 16447)
-- Name: debugging_test_cases; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.debugging_test_cases (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    is_hidden boolean NOT NULL,
    memory_limit_mb integer NOT NULL,
    problem_id bigint NOT NULL,
    timeout_ms integer NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    version integer NOT NULL,
    input_data text NOT NULL,
    output_data text,
    test_case_number integer NOT NULL
);


ALTER TABLE public.debugging_test_cases OWNER TO dumva;

--
-- TOC entry 224 (class 1259 OID 16464)
-- Name: intent_problem_code; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.intent_problem_code (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    content text NOT NULL,
    language character varying(255) NOT NULL,
    problem_id bigint NOT NULL,
    version integer NOT NULL
);


ALTER TABLE public.intent_problem_code OWNER TO dumva;

--
-- TOC entry 225 (class 1259 OID 16478)
-- Name: intent_question_answers; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.intent_question_answers (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    answer text NOT NULL,
    end_line integer NOT NULL,
    problem_id bigint NOT NULL,
    question text NOT NULL,
    question_number integer NOT NULL,
    start_line integer NOT NULL,
    version integer NOT NULL
);


ALTER TABLE public.intent_question_answers OWNER TO dumva;

--
-- TOC entry 226 (class 1259 OID 16495)
-- Name: problem_base; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.problem_base (
    problem_id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    author_user_email character varying(255),
    author_user_id bigint NOT NULL,
    author_user_name character varying(255),
    problem_mode character varying(255) NOT NULL,
    problem_no bigint NOT NULL,
    problem_type character varying(255) NOT NULL,
    CONSTRAINT problem_base_problem_mode_check CHECK (((problem_mode)::text = ANY ((ARRAY['PRACTICE'::character varying, 'EXAM'::character varying])::text[]))),
    CONSTRAINT problem_base_problem_type_check CHECK (((problem_type)::text = ANY ((ARRAY['DEBUGGING'::character varying, 'ASSIGNMENT'::character varying, 'INTENT'::character varying, 'CODE_REVIEW'::character varying])::text[])))
);


ALTER TABLE public.problem_base OWNER TO dumva;

--
-- TOC entry 228 (class 1259 OID 16512)
-- Name: problem_tags; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.problem_tags (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    problem_id bigint NOT NULL,
    tag_id bigint NOT NULL
);


ALTER TABLE public.problem_tags OWNER TO dumva;

--
-- TOC entry 227 (class 1259 OID 16511)
-- Name: problem_tags_id_seq; Type: SEQUENCE; Schema: public; Owner: dumva
--

ALTER TABLE public.problem_tags ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.problem_tags_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 229 (class 1259 OID 16522)
-- Name: problems; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.problems (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    description text NOT NULL,
    is_current_version boolean NOT NULL,
    problem_id bigint,
    status character varying(255) NOT NULL,
    title character varying(255) NOT NULL,
    version integer NOT NULL,
    CONSTRAINT problems_status_check CHECK (((status)::text = ANY ((ARRAY['PENDING'::character varying, 'APPROVED'::character varying, 'REJECTED'::character varying, 'PUBLISHED'::character varying])::text[])))
);


ALTER TABLE public.problems OWNER TO dumva;

--
-- TOC entry 231 (class 1259 OID 16539)
-- Name: tags; Type: TABLE; Schema: public; Owner: dumva
--

CREATE TABLE public.tags (
    id bigint NOT NULL,
    created_at timestamp(6) without time zone NOT NULL,
    updated_at timestamp(6) without time zone NOT NULL,
    tag_name character varying(50) NOT NULL
);


ALTER TABLE public.tags OWNER TO dumva;

--
-- TOC entry 230 (class 1259 OID 16538)
-- Name: tags_id_seq; Type: SEQUENCE; Schema: public; Owner: dumva
--

ALTER TABLE public.tags ALTER COLUMN id ADD GENERATED BY DEFAULT AS IDENTITY (
    SEQUENCE NAME public.tags_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- TOC entry 3524 (class 0 OID 16385)
-- Dependencies: 219
-- Data for Name: assignment_problem_code; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.assignment_problem_code (id, created_at, updated_at, content, file_path, language, problem_id, project_type, version) FROM stdin;
779081299470924679	2025-11-19 20:30:56.425356	2025-11-19 20:30:56.425356	plugins {\n\tid 'java'\n\tid 'org.springframework.boot' version '3.5.7'\n\tid 'io.spring.dependency-management' version '1.1.7'\n}\n\ngroup = 'com.example'\nversion = '0.0.1-SNAPSHOT'\ndescription = 'Demo project for Spring Boot'\n\njava {\n\ttoolchain {\n\t\tlanguageVersion = JavaLanguageVersion.of(17)\n\t}\n}\n\nrepositories {\n\tmavenCentral()\n}\n\ndependencies {\n\timplementation 'org.springframework.boot:spring-boot-starter'\n\ttestImplementation 'org.springframework.boot:spring-boot-starter-test'\n\ttestRuntimeOnly 'org.junit.platform:junit-platform-launcher'\n}\n\ntasks.named('test') {\n\tuseJUnitPlatform()\n}\n	build.gradle	java	779081299181516582	PROBLEM	1
779081299491895633	2025-11-19 20:30:56.429781	2025-11-19 20:30:56.429781	#!/bin/sh\n\n#\n# Copyright © 2015-2021 the original authors.\n#\n# Licensed under the Apache License, Version 2.0 (the "License");\n# you may not use this file except in compliance with the License.\n# You may obtain a copy of the License at\n#\n#      https://www.apache.org/licenses/LICENSE-2.0\n#\n# Unless required by applicable law or agreed to in writing, software\n# distributed under the License is distributed on an "AS IS" BASIS,\n# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\n# See the License for the specific language governing permissions and\n# limitations under the License.\n#\n\n##############################################################################\n#\n#   Gradle start up script for POSIX generated by Gradle.\n#\n#   Important for running:\n#\n#   (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is\n#       noncompliant, but you have some other compliant shell such as ksh or\n#       bash, then to run this script, type that shell name before the whole\n#       command line, like:\n#\n#           ksh Gradle\n#\n#       Busybox and similar reduced shells will NOT work, because this script\n#       requires all of these POSIX shell features:\n#         * functions;\n#         * expansions «$var», «${var}», «${var:-default}», «${var+SET}»,\n#           «${var#prefix}», «${var%suffix}», and «$( cmd )»;\n#         * compound commands having a testable exit status, especially «case»;\n#         * various built-in commands including «command», «set», and «ulimit».\n#\n#   Important for patching:\n#\n#   (2) This script targets any POSIX shell, so it avoids extensions provided\n#       by Bash, Ksh, etc; in particular arrays are avoided.\n#\n#       The "traditional" practice of packing multiple parameters into a\n#       space-separated string is a well documented source of bugs and security\n#       problems, so this is (mostly) avoided, by progressively accumulating\n#       options in "$@", and eventually passing that to Java.\n#\n#       Where the inherited environment variables (DEFAULT_JVM_OPTS, JAVA_OPTS,\n#       and GRADLE_OPTS) rely on word-splitting, this is performed explicitly;\n#       see the in-line comments for details.\n#\n#       There are tweaks for specific operating systems such as AIX, CygWin,\n#       Darwin, MinGW, and NonStop.\n#\n#   (3) This script is generated from the Groovy template\n#       https://github.com/gradle/gradle/blob/HEAD/subprojects/plugins/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt\n#       within the Gradle project.\n#\n#       You can find Gradle at https://github.com/gradle/gradle/.\n#\n##############################################################################\n\n# Attempt to set APP_HOME\n\n# Resolve links: $0 may be a link\napp_path=$0\n\n# Need this for daisy-chained symlinks.\nwhile\n    APP_HOME=${app_path%"${app_path##*/}"}  # leaves a trailing /; empty if no leading path\n    [ -h "$app_path" ]\ndo\n    ls=$( ls -ld "$app_path" )\n    link=${ls#*' -> '}\n    case $link in             #(\n      /*)   app_path=$link ;; #(\n      *)    app_path=$APP_HOME$link ;;\n    esac\ndone\n\n# This is normally unused\n# shellcheck disable=SC2034\nAPP_BASE_NAME=${0##*/}\n# Discard cd standard output in case $CDPATH is set (https://github.com/gradle/gradle/issues/25036)\nAPP_HOME=$( cd "${APP_HOME:-./}" > /dev/null && pwd -P ) || exit\n\n# Use the maximum available, or set MAX_FD != -1 to use that value.\nMAX_FD=maximum\n\nwarn () {\n    echo "$*"\n} >&2\n\ndie () {\n    echo\n    echo "$*"\n    echo\n    exit 1\n} >&2\n\n# OS specific support (must be 'true' or 'false').\ncygwin=false\nmsys=false\ndarwin=false\nnonstop=false\ncase "$( uname )" in                #(\n  CYGWIN* )         cygwin=true  ;; #(\n  Darwin* )         darwin=true  ;; #(\n  MSYS* | MINGW* )  msys=true    ;; #(\n  NONSTOP* )        nonstop=true ;;\nesac\n\nCLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar\n\n\n# Determine the Java command to use to start the JVM.\nif [ -n "$JAVA_HOME" ] ; then\n    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then\n        # IBM's JDK on AIX uses strange locations for the executables\n        JAVACMD=$JAVA_HOME/jre/sh/java\n    else\n        JAVACMD=$JAVA_HOME/bin/java\n    fi\n    if [ ! -x "$JAVACMD" ] ; then\n        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME\n\nPlease set the JAVA_HOME variable in your environment to match the\nlocation of your Java installation."\n    fi\nelse\n    JAVACMD=java\n    if ! command -v java >/dev/null 2>&1\n    then\n        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.\n\nPlease set the JAVA_HOME variable in your environment to match the\nlocation of your Java installation."\n    fi\nfi\n\n# Increase the maximum file descriptors if we can.\nif ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then\n    case $MAX_FD in #(\n      max*)\n        # In POSIX sh, ulimit -H is undefined. That's why the result is checked to see if it worked.\n        # shellcheck disable=SC2039,SC3045\n        MAX_FD=$( ulimit -H -n ) ||\n            warn "Could not query maximum file descriptor limit"\n    esac\n    case $MAX_FD in  #(\n      '' | soft) :;; #(\n      *)\n        # In POSIX sh, ulimit -n is undefined. That's why the result is checked to see if it worked.\n        # shellcheck disable=SC2039,SC3045\n        ulimit -n "$MAX_FD" ||\n            warn "Could not set maximum file descriptor limit to $MAX_FD"\n    esac\nfi\n\n# Collect all arguments for the java command, stacking in reverse order:\n#   * args from the command line\n#   * the main class name\n#   * -classpath\n#   * -D...appname settings\n#   * --module-path (only if needed)\n#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and GRADLE_OPTS environment variables.\n\n# For Cygwin or MSYS, switch paths to Windows format before running java\nif "$cygwin" || "$msys" ; then\n    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )\n    CLASSPATH=$( cygpath --path --mixed "$CLASSPATH" )\n\n    JAVACMD=$( cygpath --unix "$JAVACMD" )\n\n    # Now convert the arguments - kludge to limit ourselves to /bin/sh\n    for arg do\n        if\n            case $arg in                                #(\n              -*)   false ;;                            # don't mess with options #(\n              /?*)  t=${arg#/} t=/${t%%/*}              # looks like a POSIX filepath\n                    [ -e "$t" ] ;;                      #(\n              *)    false ;;\n            esac\n        then\n            arg=$( cygpath --path --ignore --mixed "$arg" )\n        fi\n        # Roll the args list around exactly as many times as the number of\n        # args, so each arg winds up back in the position where it started, but\n        # possibly modified.\n        #\n        # NB: a `for` loop captures its iteration list before it begins, so\n        # changing the positional parameters here affects neither the number of\n        # iterations, nor the values presented in `arg`.\n        shift                   # remove old arg\n        set -- "$@" "$arg"      # push replacement arg\n    done\nfi\n\n\n# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.\nDEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'\n\n# Collect all arguments for the java command:\n#   * DEFAULT_JVM_OPTS, JAVA_OPTS, JAVA_OPTS, and optsEnvironmentVar are not allowed to contain shell fragments,\n#     and any embedded shellness will be escaped.\n#   * For example: A user cannot expect ${Hostname} to be expanded, as it is an environment variable and will be\n#     treated as '${Hostname}' itself on the command line.\n\nset -- \\\n        "-Dorg.gradle.appname=$APP_BASE_NAME" \\\n        -classpath "$CLASSPATH" \\\n        org.gradle.wrapper.GradleWrapperMain \\\n        "$@"\n\n# Stop when "xargs" is not available.\nif ! command -v xargs >/dev/null 2>&1\nthen\n    die "xargs is not available"\nfi\n\n# Use "xargs" to parse quoted args.\n#\n# With -n1 it outputs one arg per line, with the quotes and backslashes removed.\n#\n# In Bash we could simply go:\n#\n#   readarray ARGS < <( xargs -n1 <<<"$var" ) &&\n#   set -- "${ARGS[@]}" "$@"\n#\n# but POSIX shell has neither arrays nor command substitution, so instead we\n# post-process each arg (as a line of input to sed) to backslash-escape any\n# character that might be a shell metacharacter, then use eval to reverse\n# that process (while maintaining the separation between arguments), and wrap\n# the whole thing up as a single "set" statement.\n#\n# This will of course break if any of these variables contains a newline or\n# an unmatched quote.\n#\n\neval "set -- $(\n        printf '%s\\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |\n        xargs -n1 |\n        sed ' s~[^-[:alnum:]+,./:=@_]~\\\\&~g; ' |\n        tr '\\n' ' '\n    )" '"$@"'\n\nexec "$JAVACMD" "$@"\n	gradlew	java	779081299181516582	PROBLEM	1
779081299491895634	2025-11-19 20:30:56.430042	2025-11-19 20:30:56.430042	@rem\r\n@rem Copyright 2015 the original author or authors.\r\n@rem\r\n@rem Licensed under the Apache License, Version 2.0 (the "License");\r\n@rem you may not use this file except in compliance with the License.\r\n@rem You may obtain a copy of the License at\r\n@rem\r\n@rem      https://www.apache.org/licenses/LICENSE-2.0\r\n@rem\r\n@rem Unless required by applicable law or agreed to in writing, software\r\n@rem distributed under the License is distributed on an "AS IS" BASIS,\r\n@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\r\n@rem See the License for the specific language governing permissions and\r\n@rem limitations under the License.\r\n@rem\r\n\r\n@if "%DEBUG%"=="" @echo off\r\n@rem ##########################################################################\r\n@rem\r\n@rem  Gradle startup script for Windows\r\n@rem\r\n@rem ##########################################################################\r\n\r\n@rem Set local scope for the variables with windows NT shell\r\nif "%OS%"=="Windows_NT" setlocal\r\n\r\nset DIRNAME=%~dp0\r\nif "%DIRNAME%"=="" set DIRNAME=.\r\n@rem This is normally unused\r\nset APP_BASE_NAME=%~n0\r\nset APP_HOME=%DIRNAME%\r\n\r\n@rem Resolve any "." and ".." in APP_HOME to make it shorter.\r\nfor %%i in ("%APP_HOME%") do set APP_HOME=%%~fi\r\n\r\n@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.\r\nset DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"\r\n\r\n@rem Find java.exe\r\nif defined JAVA_HOME goto findJavaFromJavaHome\r\n\r\nset JAVA_EXE=java.exe\r\n%JAVA_EXE% -version >NUL 2>&1\r\nif %ERRORLEVEL% equ 0 goto execute\r\n\r\necho.\r\necho ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.\r\necho.\r\necho Please set the JAVA_HOME variable in your environment to match the\r\necho location of your Java installation.\r\n\r\ngoto fail\r\n\r\n:findJavaFromJavaHome\r\nset JAVA_HOME=%JAVA_HOME:"=%\r\nset JAVA_EXE=%JAVA_HOME%/bin/java.exe\r\n\r\nif exist "%JAVA_EXE%" goto execute\r\n\r\necho.\r\necho ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%\r\necho.\r\necho Please set the JAVA_HOME variable in your environment to match the\r\necho location of your Java installation.\r\n\r\ngoto fail\r\n\r\n:execute\r\n@rem Setup the command line\r\n\r\nset CLASSPATH=%APP_HOME%\\gradle\\wrapper\\gradle-wrapper.jar\r\n\r\n\r\n@rem Execute Gradle\r\n"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*\r\n\r\n:end\r\n@rem End local scope for the variables with windows NT shell\r\nif %ERRORLEVEL% equ 0 goto mainEnd\r\n\r\n:fail\r\nrem Set variable GRADLE_EXIT_CONSOLE if you need the _script_ return code instead of\r\nrem the _cmd.exe /c_ return code!\r\nset EXIT_CODE=%ERRORLEVEL%\r\nif %EXIT_CODE% equ 0 set EXIT_CODE=1\r\nif not ""=="%GRADLE_EXIT_CONSOLE%" exit %EXIT_CODE%\r\nexit /b %EXIT_CODE%\r\n\r\n:mainEnd\r\nif "%OS%"=="Windows_NT" endlocal\r\n\r\n:omega\r\n	gradlew.bat	java	779081299181516582	PROBLEM	1
779081299496089027	2025-11-19 20:30:56.430313	2025-11-19 20:30:56.430313	rootProject.name = 'test'\n	settings.gradle	java	779081299181516582	PROBLEM	1
779081299496089028	2025-11-19 20:30:56.430556	2025-11-19 20:30:56.430556	package com.example.test;\r\n\r\nimport org.junit.jupiter.api.DisplayName;\r\nimport org.junit.jupiter.api.Test;\r\n\r\nimport static org.junit.jupiter.api.Assertions.assertEquals;\r\n\r\npublic class CalculatorTest {\r\n    private final Calculator calculator = new Calculator();\r\n\r\n    @Test\r\n    @DisplayName("더하기 테스트")\r\n    void testAdd() {\r\n        assertEquals(5, calculator.add(2, 3));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("빼기 테스트")\r\n    void testSubtract() {\r\n        assertEquals(1, calculator.subtract(3, 2));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("곱하기 테스트")\r\n    void testMultiply() {\r\n        assertEquals(6, calculator.multiply(2, 3));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("나누기 테스트")\r\n    void testDivide() {\r\n        assertEquals(2.5, calculator.divide(5, 2));\r\n    }\r\n}\r\n	src/test/java/com/example/test/CalculatorTest.java	java	779081299181516582	PROBLEM	1
779081299496089029	2025-11-19 20:30:56.430792	2025-11-19 20:30:56.430792	package com.example.test;\n\nimport org.junit.jupiter.api.Test;\nimport org.springframework.boot.test.context.SpringBootTest;\n\n@SpringBootTest\nclass TestApplicationTests {\n\n\t@Test\n\tvoid contextLoads() {\n\t}\n\n}\n	src/test/java/com/example/test/TestApplicationTests.java	java	779081299181516582	PROBLEM	1
779081299496089030	2025-11-19 20:30:56.431043	2025-11-19 20:30:56.431043	spring.application.name=test\n	src/main/resources/application.properties	java	779081299181516582	PROBLEM	1
779081299500281868	2025-11-19 20:30:56.431664	2025-11-19 20:30:56.431664	package com.example.test;\r\n\r\nimport org.springframework.stereotype.Service;\r\n\r\n@Service\r\npublic class Calculator {\r\n\r\n    public int add(int a, int b) {\r\n        return 0;\r\n    }\r\n\r\n    public int subtract(int a, int b) {\r\n        return 0;\r\n    }\r\n\r\n    public int multiply(int a, int b) {\r\n        return 0;\r\n    }\r\n\r\n    public double divide(int a, int b) {\r\n        return 0;\r\n    }\r\n}\r\n	src/main/java/com/example/test/Calculator.java	java	779081299181516582	PROBLEM	1
779081299500281869	2025-11-19 20:30:56.431974	2025-11-19 20:30:56.431974	package com.example.test;\n\nimport org.springframework.boot.SpringApplication;\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\n\n@SpringBootApplication\npublic class TestApplication {\n\n\tpublic static void main(String[] args) {\n\t\tSpringApplication.run(TestApplication.class, args);\n\t}\n\n}\n	src/main/java/com/example/test/TestApplication.java	java	779081299181516582	PROBLEM	1
779081299504477750	2025-11-19 20:30:56.432584	2025-11-19 20:30:56.432584	plugins {\n\tid 'java'\n\tid 'org.springframework.boot' version '3.5.7'\n\tid 'io.spring.dependency-management' version '1.1.7'\n}\n\ngroup = 'com.example'\nversion = '0.0.1-SNAPSHOT'\ndescription = 'Demo project for Spring Boot'\n\njava {\n\ttoolchain {\n\t\tlanguageVersion = JavaLanguageVersion.of(17)\n\t}\n}\n\nrepositories {\n\tmavenCentral()\n}\n\ndependencies {\n\timplementation 'org.springframework.boot:spring-boot-starter'\n\ttestImplementation 'org.springframework.boot:spring-boot-starter-test'\n\ttestRuntimeOnly 'org.junit.platform:junit-platform-launcher'\n}\n\ntasks.named('test') {\n\tuseJUnitPlatform()\n}\n	build.gradle	java	779081299181516582	SOLUTION	1
779081299504477751	2025-11-19 20:30:56.432806	2025-11-19 20:30:56.432806	#!/bin/sh\n\n#\n# Copyright © 2015-2021 the original authors.\n#\n# Licensed under the Apache License, Version 2.0 (the "License");\n# you may not use this file except in compliance with the License.\n# You may obtain a copy of the License at\n#\n#      https://www.apache.org/licenses/LICENSE-2.0\n#\n# Unless required by applicable law or agreed to in writing, software\n# distributed under the License is distributed on an "AS IS" BASIS,\n# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\n# See the License for the specific language governing permissions and\n# limitations under the License.\n#\n\n##############################################################################\n#\n#   Gradle start up script for POSIX generated by Gradle.\n#\n#   Important for running:\n#\n#   (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is\n#       noncompliant, but you have some other compliant shell such as ksh or\n#       bash, then to run this script, type that shell name before the whole\n#       command line, like:\n#\n#           ksh Gradle\n#\n#       Busybox and similar reduced shells will NOT work, because this script\n#       requires all of these POSIX shell features:\n#         * functions;\n#         * expansions «$var», «${var}», «${var:-default}», «${var+SET}»,\n#           «${var#prefix}», «${var%suffix}», and «$( cmd )»;\n#         * compound commands having a testable exit status, especially «case»;\n#         * various built-in commands including «command», «set», and «ulimit».\n#\n#   Important for patching:\n#\n#   (2) This script targets any POSIX shell, so it avoids extensions provided\n#       by Bash, Ksh, etc; in particular arrays are avoided.\n#\n#       The "traditional" practice of packing multiple parameters into a\n#       space-separated string is a well documented source of bugs and security\n#       problems, so this is (mostly) avoided, by progressively accumulating\n#       options in "$@", and eventually passing that to Java.\n#\n#       Where the inherited environment variables (DEFAULT_JVM_OPTS, JAVA_OPTS,\n#       and GRADLE_OPTS) rely on word-splitting, this is performed explicitly;\n#       see the in-line comments for details.\n#\n#       There are tweaks for specific operating systems such as AIX, CygWin,\n#       Darwin, MinGW, and NonStop.\n#\n#   (3) This script is generated from the Groovy template\n#       https://github.com/gradle/gradle/blob/HEAD/subprojects/plugins/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt\n#       within the Gradle project.\n#\n#       You can find Gradle at https://github.com/gradle/gradle/.\n#\n##############################################################################\n\n# Attempt to set APP_HOME\n\n# Resolve links: $0 may be a link\napp_path=$0\n\n# Need this for daisy-chained symlinks.\nwhile\n    APP_HOME=${app_path%"${app_path##*/}"}  # leaves a trailing /; empty if no leading path\n    [ -h "$app_path" ]\ndo\n    ls=$( ls -ld "$app_path" )\n    link=${ls#*' -> '}\n    case $link in             #(\n      /*)   app_path=$link ;; #(\n      *)    app_path=$APP_HOME$link ;;\n    esac\ndone\n\n# This is normally unused\n# shellcheck disable=SC2034\nAPP_BASE_NAME=${0##*/}\n# Discard cd standard output in case $CDPATH is set (https://github.com/gradle/gradle/issues/25036)\nAPP_HOME=$( cd "${APP_HOME:-./}" > /dev/null && pwd -P ) || exit\n\n# Use the maximum available, or set MAX_FD != -1 to use that value.\nMAX_FD=maximum\n\nwarn () {\n    echo "$*"\n} >&2\n\ndie () {\n    echo\n    echo "$*"\n    echo\n    exit 1\n} >&2\n\n# OS specific support (must be 'true' or 'false').\ncygwin=false\nmsys=false\ndarwin=false\nnonstop=false\ncase "$( uname )" in                #(\n  CYGWIN* )         cygwin=true  ;; #(\n  Darwin* )         darwin=true  ;; #(\n  MSYS* | MINGW* )  msys=true    ;; #(\n  NONSTOP* )        nonstop=true ;;\nesac\n\nCLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar\n\n\n# Determine the Java command to use to start the JVM.\nif [ -n "$JAVA_HOME" ] ; then\n    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then\n        # IBM's JDK on AIX uses strange locations for the executables\n        JAVACMD=$JAVA_HOME/jre/sh/java\n    else\n        JAVACMD=$JAVA_HOME/bin/java\n    fi\n    if [ ! -x "$JAVACMD" ] ; then\n        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME\n\nPlease set the JAVA_HOME variable in your environment to match the\nlocation of your Java installation."\n    fi\nelse\n    JAVACMD=java\n    if ! command -v java >/dev/null 2>&1\n    then\n        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.\n\nPlease set the JAVA_HOME variable in your environment to match the\nlocation of your Java installation."\n    fi\nfi\n\n# Increase the maximum file descriptors if we can.\nif ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then\n    case $MAX_FD in #(\n      max*)\n        # In POSIX sh, ulimit -H is undefined. That's why the result is checked to see if it worked.\n        # shellcheck disable=SC2039,SC3045\n        MAX_FD=$( ulimit -H -n ) ||\n            warn "Could not query maximum file descriptor limit"\n    esac\n    case $MAX_FD in  #(\n      '' | soft) :;; #(\n      *)\n        # In POSIX sh, ulimit -n is undefined. That's why the result is checked to see if it worked.\n        # shellcheck disable=SC2039,SC3045\n        ulimit -n "$MAX_FD" ||\n            warn "Could not set maximum file descriptor limit to $MAX_FD"\n    esac\nfi\n\n# Collect all arguments for the java command, stacking in reverse order:\n#   * args from the command line\n#   * the main class name\n#   * -classpath\n#   * -D...appname settings\n#   * --module-path (only if needed)\n#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and GRADLE_OPTS environment variables.\n\n# For Cygwin or MSYS, switch paths to Windows format before running java\nif "$cygwin" || "$msys" ; then\n    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )\n    CLASSPATH=$( cygpath --path --mixed "$CLASSPATH" )\n\n    JAVACMD=$( cygpath --unix "$JAVACMD" )\n\n    # Now convert the arguments - kludge to limit ourselves to /bin/sh\n    for arg do\n        if\n            case $arg in                                #(\n              -*)   false ;;                            # don't mess with options #(\n              /?*)  t=${arg#/} t=/${t%%/*}              # looks like a POSIX filepath\n                    [ -e "$t" ] ;;                      #(\n              *)    false ;;\n            esac\n        then\n            arg=$( cygpath --path --ignore --mixed "$arg" )\n        fi\n        # Roll the args list around exactly as many times as the number of\n        # args, so each arg winds up back in the position where it started, but\n        # possibly modified.\n        #\n        # NB: a `for` loop captures its iteration list before it begins, so\n        # changing the positional parameters here affects neither the number of\n        # iterations, nor the values presented in `arg`.\n        shift                   # remove old arg\n        set -- "$@" "$arg"      # push replacement arg\n    done\nfi\n\n\n# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.\nDEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'\n\n# Collect all arguments for the java command:\n#   * DEFAULT_JVM_OPTS, JAVA_OPTS, JAVA_OPTS, and optsEnvironmentVar are not allowed to contain shell fragments,\n#     and any embedded shellness will be escaped.\n#   * For example: A user cannot expect ${Hostname} to be expanded, as it is an environment variable and will be\n#     treated as '${Hostname}' itself on the command line.\n\nset -- \\\n        "-Dorg.gradle.appname=$APP_BASE_NAME" \\\n        -classpath "$CLASSPATH" \\\n        org.gradle.wrapper.GradleWrapperMain \\\n        "$@"\n\n# Stop when "xargs" is not available.\nif ! command -v xargs >/dev/null 2>&1\nthen\n    die "xargs is not available"\nfi\n\n# Use "xargs" to parse quoted args.\n#\n# With -n1 it outputs one arg per line, with the quotes and backslashes removed.\n#\n# In Bash we could simply go:\n#\n#   readarray ARGS < <( xargs -n1 <<<"$var" ) &&\n#   set -- "${ARGS[@]}" "$@"\n#\n# but POSIX shell has neither arrays nor command substitution, so instead we\n# post-process each arg (as a line of input to sed) to backslash-escape any\n# character that might be a shell metacharacter, then use eval to reverse\n# that process (while maintaining the separation between arguments), and wrap\n# the whole thing up as a single "set" statement.\n#\n# This will of course break if any of these variables contains a newline or\n# an unmatched quote.\n#\n\neval "set -- $(\n        printf '%s\\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |\n        xargs -n1 |\n        sed ' s~[^-[:alnum:]+,./:=@_]~\\\\&~g; ' |\n        tr '\\n' ' '\n    )" '"$@"'\n\nexec "$JAVACMD" "$@"\n	gradlew	java	779081299181516582	SOLUTION	1
779081299504477752	2025-11-19 20:30:56.433032	2025-11-19 20:30:56.433032	@rem\r\n@rem Copyright 2015 the original author or authors.\r\n@rem\r\n@rem Licensed under the Apache License, Version 2.0 (the "License");\r\n@rem you may not use this file except in compliance with the License.\r\n@rem You may obtain a copy of the License at\r\n@rem\r\n@rem      https://www.apache.org/licenses/LICENSE-2.0\r\n@rem\r\n@rem Unless required by applicable law or agreed to in writing, software\r\n@rem distributed under the License is distributed on an "AS IS" BASIS,\r\n@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\r\n@rem See the License for the specific language governing permissions and\r\n@rem limitations under the License.\r\n@rem\r\n\r\n@if "%DEBUG%"=="" @echo off\r\n@rem ##########################################################################\r\n@rem\r\n@rem  Gradle startup script for Windows\r\n@rem\r\n@rem ##########################################################################\r\n\r\n@rem Set local scope for the variables with windows NT shell\r\nif "%OS%"=="Windows_NT" setlocal\r\n\r\nset DIRNAME=%~dp0\r\nif "%DIRNAME%"=="" set DIRNAME=.\r\n@rem This is normally unused\r\nset APP_BASE_NAME=%~n0\r\nset APP_HOME=%DIRNAME%\r\n\r\n@rem Resolve any "." and ".." in APP_HOME to make it shorter.\r\nfor %%i in ("%APP_HOME%") do set APP_HOME=%%~fi\r\n\r\n@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.\r\nset DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"\r\n\r\n@rem Find java.exe\r\nif defined JAVA_HOME goto findJavaFromJavaHome\r\n\r\nset JAVA_EXE=java.exe\r\n%JAVA_EXE% -version >NUL 2>&1\r\nif %ERRORLEVEL% equ 0 goto execute\r\n\r\necho.\r\necho ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.\r\necho.\r\necho Please set the JAVA_HOME variable in your environment to match the\r\necho location of your Java installation.\r\n\r\ngoto fail\r\n\r\n:findJavaFromJavaHome\r\nset JAVA_HOME=%JAVA_HOME:"=%\r\nset JAVA_EXE=%JAVA_HOME%/bin/java.exe\r\n\r\nif exist "%JAVA_EXE%" goto execute\r\n\r\necho.\r\necho ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%\r\necho.\r\necho Please set the JAVA_HOME variable in your environment to match the\r\necho location of your Java installation.\r\n\r\ngoto fail\r\n\r\n:execute\r\n@rem Setup the command line\r\n\r\nset CLASSPATH=%APP_HOME%\\gradle\\wrapper\\gradle-wrapper.jar\r\n\r\n\r\n@rem Execute Gradle\r\n"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*\r\n\r\n:end\r\n@rem End local scope for the variables with windows NT shell\r\nif %ERRORLEVEL% equ 0 goto mainEnd\r\n\r\n:fail\r\nrem Set variable GRADLE_EXIT_CONSOLE if you need the _script_ return code instead of\r\nrem the _cmd.exe /c_ return code!\r\nset EXIT_CODE=%ERRORLEVEL%\r\nif %EXIT_CODE% equ 0 set EXIT_CODE=1\r\nif not ""=="%GRADLE_EXIT_CONSOLE%" exit %EXIT_CODE%\r\nexit /b %EXIT_CODE%\r\n\r\n:mainEnd\r\nif "%OS%"=="Windows_NT" endlocal\r\n\r\n:omega\r\n	gradlew.bat	java	779081299181516582	SOLUTION	1
779081299508672416	2025-11-19 20:30:56.43329	2025-11-19 20:30:56.43329	rootProject.name = 'test'\n	settings.gradle	java	779081299181516582	SOLUTION	1
779081299512867348	2025-11-19 20:30:56.43421	2025-11-19 20:30:56.43421	package com.example.test;\r\n\r\nimport org.junit.jupiter.api.DisplayName;\r\nimport org.junit.jupiter.api.Test;\r\n\r\nimport static org.junit.jupiter.api.Assertions.assertEquals;\r\n\r\npublic class CalculatorTest {\r\n    private final Calculator calculator = new Calculator();\r\n\r\n    @Test\r\n    @DisplayName("더하기 테스트")\r\n    void testAdd() {\r\n        assertEquals(5, calculator.add(2, 3));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("빼기 테스트")\r\n    void testSubtract() {\r\n        assertEquals(1, calculator.subtract(3, 2));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("곱하기 테스트")\r\n    void testMultiply() {\r\n        assertEquals(6, calculator.multiply(2, 3));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("나누기 테스트")\r\n    void testDivide() {\r\n        assertEquals(2.5, calculator.divide(5, 2));\r\n    }\r\n}\r\n	src/test/java/com/example/test/CalculatorTest.java	java	779081299181516582	SOLUTION	1
779081299521254859	2025-11-19 20:30:56.43675	2025-11-19 20:30:56.43675	package com.example.test;\n\nimport org.junit.jupiter.api.Test;\nimport org.springframework.boot.test.context.SpringBootTest;\n\n@SpringBootTest\nclass TestApplicationTests {\n\n\t@Test\n\tvoid contextLoads() {\n\t}\n\n}\n	src/test/java/com/example/test/TestApplicationTests.java	java	779081299181516582	SOLUTION	1
779081299521254860	2025-11-19 20:30:56.437023	2025-11-19 20:30:56.437023	spring.application.name=test\n	src/main/resources/application.properties	java	779081299181516582	SOLUTION	1
779081299525451590	2025-11-19 20:30:56.43729	2025-11-19 20:30:56.43729	package com.example.test;\r\n\r\nimport org.springframework.stereotype.Service;\r\n\r\n@Service\r\npublic class Calculator {\r\n\r\n    public int add(int a, int b) {\r\n        return a + b;\r\n    }\r\n\r\n    public int subtract(int a, int b) {\r\n        return a - b;\r\n    }\r\n\r\n    public int multiply(int a, int b) {\r\n        return a * b;\r\n    }\r\n\r\n    public double divide(int a, int b) {\r\n\tif (b == 0) return 0;\r\n        return a / b;\r\n    }\r\n}\r\n	src/main/java/com/example/test/Calculator.java	java	779081299181516582	SOLUTION	1
779081299525451591	2025-11-19 20:30:56.437525	2025-11-19 20:30:56.437525	package com.example.test;\n\nimport org.springframework.boot.SpringApplication;\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\n\n@SpringBootApplication\npublic class TestApplication {\n\n\tpublic static void main(String[] args) {\n\t\tSpringApplication.run(TestApplication.class, args);\n\t}\n\n}\n	src/main/java/com/example/test/TestApplication.java	java	779081299181516582	SOLUTION	1
779083615527845189	2025-11-19 20:40:08.615541	2025-11-19 20:40:08.615541	plugins {\n\tid 'java'\n\tid 'org.springframework.boot' version '3.5.7'\n\tid 'io.spring.dependency-management' version '1.1.7'\n}\n\ngroup = 'com.example'\nversion = '0.0.1-SNAPSHOT'\ndescription = 'Demo project for Spring Boot'\n\njava {\n\ttoolchain {\n\t\tlanguageVersion = JavaLanguageVersion.of(17)\n\t}\n}\n\nrepositories {\n\tmavenCentral()\n}\n\ndependencies {\n\timplementation 'org.springframework.boot:spring-boot-starter'\n\ttestImplementation 'org.springframework.boot:spring-boot-starter-test'\n\ttestRuntimeOnly 'org.junit.platform:junit-platform-launcher'\n}\n\ntasks.named('test') {\n\tuseJUnitPlatform()\n}\n	build.gradle	java	779083615519455850	PROBLEM	1
779083615527845190	2025-11-19 20:40:08.615839	2025-11-19 20:40:08.615839	#!/bin/sh\n\n#\n# Copyright © 2015-2021 the original authors.\n#\n# Licensed under the Apache License, Version 2.0 (the "License");\n# you may not use this file except in compliance with the License.\n# You may obtain a copy of the License at\n#\n#      https://www.apache.org/licenses/LICENSE-2.0\n#\n# Unless required by applicable law or agreed to in writing, software\n# distributed under the License is distributed on an "AS IS" BASIS,\n# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\n# See the License for the specific language governing permissions and\n# limitations under the License.\n#\n# SPDX-License-Identifier: Apache-2.0\n#\n\n##############################################################################\n#\n#   Gradle start up script for POSIX generated by Gradle.\n#\n#   Important for running:\n#\n#   (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is\n#       noncompliant, but you have some other compliant shell such as ksh or\n#       bash, then to run this script, type that shell name before the whole\n#       command line, like:\n#\n#           ksh Gradle\n#\n#       Busybox and similar reduced shells will NOT work, because this script\n#       requires all of these POSIX shell features:\n#         * functions;\n#         * expansions «$var», «${var}», «${var:-default}», «${var+SET}»,\n#           «${var#prefix}», «${var%suffix}», and «$( cmd )»;\n#         * compound commands having a testable exit status, especially «case»;\n#         * various built-in commands including «command», «set», and «ulimit».\n#\n#   Important for patching:\n#\n#   (2) This script targets any POSIX shell, so it avoids extensions provided\n#       by Bash, Ksh, etc; in particular arrays are avoided.\n#\n#       The "traditional" practice of packing multiple parameters into a\n#       space-separated string is a well documented source of bugs and security\n#       problems, so this is (mostly) avoided, by progressively accumulating\n#       options in "$@", and eventually passing that to Java.\n#\n#       Where the inherited environment variables (DEFAULT_JVM_OPTS, JAVA_OPTS,\n#       and GRADLE_OPTS) rely on word-splitting, this is performed explicitly;\n#       see the in-line comments for details.\n#\n#       There are tweaks for specific operating systems such as AIX, CygWin,\n#       Darwin, MinGW, and NonStop.\n#\n#   (3) This script is generated from the Groovy template\n#       https://github.com/gradle/gradle/blob/HEAD/platforms/jvm/plugins-application/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt\n#       within the Gradle project.\n#\n#       You can find Gradle at https://github.com/gradle/gradle/.\n#\n##############################################################################\n\n# Attempt to set APP_HOME\n\n# Resolve links: $0 may be a link\napp_path=$0\n\n# Need this for daisy-chained symlinks.\nwhile\n    APP_HOME=${app_path%"${app_path##*/}"}  # leaves a trailing /; empty if no leading path\n    [ -h "$app_path" ]\ndo\n    ls=$( ls -ld "$app_path" )\n    link=${ls#*' -> '}\n    case $link in             #(\n      /*)   app_path=$link ;; #(\n      *)    app_path=$APP_HOME$link ;;\n    esac\ndone\n\n# This is normally unused\n# shellcheck disable=SC2034\nAPP_BASE_NAME=${0##*/}\n# Discard cd standard output in case $CDPATH is set (https://github.com/gradle/gradle/issues/25036)\nAPP_HOME=$( cd -P "${APP_HOME:-./}" > /dev/null && printf '%s\\n' "$PWD" ) || exit\n\n# Use the maximum available, or set MAX_FD != -1 to use that value.\nMAX_FD=maximum\n\nwarn () {\n    echo "$*"\n} >&2\n\ndie () {\n    echo\n    echo "$*"\n    echo\n    exit 1\n} >&2\n\n# OS specific support (must be 'true' or 'false').\ncygwin=false\nmsys=false\ndarwin=false\nnonstop=false\ncase "$( uname )" in                #(\n  CYGWIN* )         cygwin=true  ;; #(\n  Darwin* )         darwin=true  ;; #(\n  MSYS* | MINGW* )  msys=true    ;; #(\n  NONSTOP* )        nonstop=true ;;\nesac\n\nCLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar\n\n\n# Determine the Java command to use to start the JVM.\nif [ -n "$JAVA_HOME" ] ; then\n    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then\n        # IBM's JDK on AIX uses strange locations for the executables\n        JAVACMD=$JAVA_HOME/jre/sh/java\n    else\n        JAVACMD=$JAVA_HOME/bin/java\n    fi\n    if [ ! -x "$JAVACMD" ] ; then\n        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME\n\nPlease set the JAVA_HOME variable in your environment to match the\nlocation of your Java installation."\n    fi\nelse\n    JAVACMD=java\n    if ! command -v java >/dev/null 2>&1\n    then\n        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.\n\nPlease set the JAVA_HOME variable in your environment to match the\nlocation of your Java installation."\n    fi\nfi\n\n# Increase the maximum file descriptors if we can.\nif ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then\n    case $MAX_FD in #(\n      max*)\n        # In POSIX sh, ulimit -H is undefined. That's why the result is checked to see if it worked.\n        # shellcheck disable=SC2039,SC3045\n        MAX_FD=$( ulimit -H -n ) ||\n            warn "Could not query maximum file descriptor limit"\n    esac\n    case $MAX_FD in  #(\n      '' | soft) :;; #(\n      *)\n        # In POSIX sh, ulimit -n is undefined. That's why the result is checked to see if it worked.\n        # shellcheck disable=SC2039,SC3045\n        ulimit -n "$MAX_FD" ||\n            warn "Could not set maximum file descriptor limit to $MAX_FD"\n    esac\nfi\n\n# Collect all arguments for the java command, stacking in reverse order:\n#   * args from the command line\n#   * the main class name\n#   * -classpath\n#   * -D...appname settings\n#   * --module-path (only if needed)\n#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and GRADLE_OPTS environment variables.\n\n# For Cygwin or MSYS, switch paths to Windows format before running java\nif "$cygwin" || "$msys" ; then\n    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )\n    CLASSPATH=$( cygpath --path --mixed "$CLASSPATH" )\n\n    JAVACMD=$( cygpath --unix "$JAVACMD" )\n\n    # Now convert the arguments - kludge to limit ourselves to /bin/sh\n    for arg do\n        if\n            case $arg in                                #(\n              -*)   false ;;                            # don't mess with options #(\n              /?*)  t=${arg#/} t=/${t%%/*}              # looks like a POSIX filepath\n                    [ -e "$t" ] ;;                      #(\n              *)    false ;;\n            esac\n        then\n            arg=$( cygpath --path --ignore --mixed "$arg" )\n        fi\n        # Roll the args list around exactly as many times as the number of\n        # args, so each arg winds up back in the position where it started, but\n        # possibly modified.\n        #\n        # NB: a `for` loop captures its iteration list before it begins, so\n        # changing the positional parameters here affects neither the number of\n        # iterations, nor the values presented in `arg`.\n        shift                   # remove old arg\n        set -- "$@" "$arg"      # push replacement arg\n    done\nfi\n\n\n# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.\nDEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'\n\n# Collect all arguments for the java command:\n#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and optsEnvironmentVar are not allowed to contain shell fragments,\n#     and any embedded shellness will be escaped.\n#   * For example: A user cannot expect ${Hostname} to be expanded, as it is an environment variable and will be\n#     treated as '${Hostname}' itself on the command line.\n\nset -- \\\n        "-Dorg.gradle.appname=$APP_BASE_NAME" \\\n        -classpath "$CLASSPATH" \\\n        org.gradle.wrapper.GradleWrapperMain \\\n        "$@"\n\n# Stop when "xargs" is not available.\nif ! command -v xargs >/dev/null 2>&1\nthen\n    die "xargs is not available"\nfi\n\n# Use "xargs" to parse quoted args.\n#\n# With -n1 it outputs one arg per line, with the quotes and backslashes removed.\n#\n# In Bash we could simply go:\n#\n#   readarray ARGS < <( xargs -n1 <<<"$var" ) &&\n#   set -- "${ARGS[@]}" "$@"\n#\n# but POSIX shell has neither arrays nor command substitution, so instead we\n# post-process each arg (as a line of input to sed) to backslash-escape any\n# character that might be a shell metacharacter, then use eval to reverse\n# that process (while maintaining the separation between arguments), and wrap\n# the whole thing up as a single "set" statement.\n#\n# This will of course break if any of these variables contains a newline or\n# an unmatched quote.\n#\n\neval "set -- $(\n        printf '%s\\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |\n        xargs -n1 |\n        sed ' s~[^-[:alnum:]+,./:=@_]~\\\\&~g; ' |\n        tr '\\n' ' '\n    )" '"$@"'\n\nexec "$JAVACMD" "$@"\n	gradlew	java	779083615519455850	PROBLEM	1
779083615532038822	2025-11-19 20:40:08.616131	2025-11-19 20:40:08.616131	@rem\r\n@rem Copyright 2015 the original author or authors.\r\n@rem\r\n@rem Licensed under the Apache License, Version 2.0 (the "License");\r\n@rem you may not use this file except in compliance with the License.\r\n@rem You may obtain a copy of the License at\r\n@rem\r\n@rem      https://www.apache.org/licenses/LICENSE-2.0\r\n@rem\r\n@rem Unless required by applicable law or agreed to in writing, software\r\n@rem distributed under the License is distributed on an "AS IS" BASIS,\r\n@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\r\n@rem See the License for the specific language governing permissions and\r\n@rem limitations under the License.\r\n@rem\r\n@rem SPDX-License-Identifier: Apache-2.0\r\n@rem\r\n\r\n@if "%DEBUG%"=="" @echo off\r\n@rem ##########################################################################\r\n@rem\r\n@rem  Gradle startup script for Windows\r\n@rem\r\n@rem ##########################################################################\r\n\r\n@rem Set local scope for the variables with windows NT shell\r\nif "%OS%"=="Windows_NT" setlocal\r\n\r\nset DIRNAME=%~dp0\r\nif "%DIRNAME%"=="" set DIRNAME=.\r\n@rem This is normally unused\r\nset APP_BASE_NAME=%~n0\r\nset APP_HOME=%DIRNAME%\r\n\r\n@rem Resolve any "." and ".." in APP_HOME to make it shorter.\r\nfor %%i in ("%APP_HOME%") do set APP_HOME=%%~fi\r\n\r\n@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.\r\nset DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"\r\n\r\n@rem Find java.exe\r\nif defined JAVA_HOME goto findJavaFromJavaHome\r\n\r\nset JAVA_EXE=java.exe\r\n%JAVA_EXE% -version >NUL 2>&1\r\nif %ERRORLEVEL% equ 0 goto execute\r\n\r\necho. 1>&2\r\necho ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH. 1>&2\r\necho. 1>&2\r\necho Please set the JAVA_HOME variable in your environment to match the 1>&2\r\necho location of your Java installation. 1>&2\r\n\r\ngoto fail\r\n\r\n:findJavaFromJavaHome\r\nset JAVA_HOME=%JAVA_HOME:"=%\r\nset JAVA_EXE=%JAVA_HOME%/bin/java.exe\r\n\r\nif exist "%JAVA_EXE%" goto execute\r\n\r\necho. 1>&2\r\necho ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME% 1>&2\r\necho. 1>&2\r\necho Please set the JAVA_HOME variable in your environment to match the 1>&2\r\necho location of your Java installation. 1>&2\r\n\r\ngoto fail\r\n\r\n:execute\r\n@rem Setup the command line\r\n\r\nset CLASSPATH=%APP_HOME%\\gradle\\wrapper\\gradle-wrapper.jar\r\n\r\n\r\n@rem Execute Gradle\r\n"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*\r\n\r\n:end\r\n@rem End local scope for the variables with windows NT shell\r\nif %ERRORLEVEL% equ 0 goto mainEnd\r\n\r\n:fail\r\nrem Set variable GRADLE_EXIT_CONSOLE if you need the _script_ return code instead of\r\nrem the _cmd.exe /c_ return code!\r\nset EXIT_CODE=%ERRORLEVEL%\r\nif %EXIT_CODE% equ 0 set EXIT_CODE=1\r\nif not ""=="%GRADLE_EXIT_CONSOLE%" exit %EXIT_CODE%\r\nexit /b %EXIT_CODE%\r\n\r\n:mainEnd\r\nif "%OS%"=="Windows_NT" endlocal\r\n\r\n:omega\r\n	gradlew.bat	java	779083615519455850	PROBLEM	1
779083615532038823	2025-11-19 20:40:08.616448	2025-11-19 20:40:08.616448	rootProject.name = 'test'\n	settings.gradle	java	779083615519455850	PROBLEM	1
779083615532038824	2025-11-19 20:40:08.616696	2025-11-19 20:40:08.616696	package com.example.test;\r\n\r\nimport org.junit.jupiter.api.DisplayName;\r\nimport org.junit.jupiter.api.Test;\r\n\r\nimport static org.junit.jupiter.api.Assertions.assertEquals;\r\n\r\npublic class CalculatorTest {\r\n    private final Calculator calculator = new Calculator();\r\n\r\n    @Test\r\n    @DisplayName("더하기 테스트")\r\n    void testAdd() {\r\n        assertEquals(5, calculator.add(2, 3));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("빼기 테스트")\r\n    void testSubtract() {\r\n        assertEquals(1, calculator.subtract(3, 2));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("곱하기 테스트")\r\n    void testMultiply() {\r\n        assertEquals(6, calculator.multiply(2, 3));\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("나누기 테스트")\r\n    void testDivide() {\r\n        assertEquals(2.5, calculator.divide(5, 2));\r\n    }\r\n}\r\n	src/test/java/com/example/test/CalculatorTest.java	java	779083615519455850	PROBLEM	1
779083615532038825	2025-11-19 20:40:08.616922	2025-11-19 20:40:08.616922	package com.example.test;\n\nimport org.junit.jupiter.api.Test;\nimport org.springframework.boot.test.context.SpringBootTest;\n\n@SpringBootTest\nclass TestApplicationTests {\n\n\t@Test\n\tvoid contextLoads() {\n\t}\n\n}\n	src/test/java/com/example/test/TestApplicationTests.java	java	779083615519455850	PROBLEM	1
779083615536231227	2025-11-19 20:40:08.617182	2025-11-19 20:40:08.617182	spring.application.name=test\n	src/main/resources/application.properties	java	779083615519455850	PROBLEM	1
779083615536231228	2025-11-19 20:40:08.617436	2025-11-19 20:40:08.617436	package com.example.test;\r\n\r\nimport org.springframework.stereotype.Service;\r\n\r\n@Service\r\npublic class Calculator {\r\n\r\n    public int add(int a, int b) {\r\n        return 0;\r\n    }\r\n\r\n    public int subtract(int a, int b) {\r\n        return 0;\r\n    }\r\n\r\n    public int multiply(int a, int b) {\r\n        return 0;\r\n    }\r\n\r\n    public double divide(int a, int b) {\r\n        return 0;\r\n    }\r\n}\r\n	src/main/java/com/example/test/Calculator.java	java	779083615519455850	PROBLEM	1
779083615536231229	2025-11-19 20:40:08.617685	2025-11-19 20:40:08.617685	package com.example.test;\n\nimport org.springframework.boot.SpringApplication;\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\n\n@SpringBootApplication\npublic class TestApplication {\n\n\tpublic static void main(String[] args) {\n\t\tSpringApplication.run(TestApplication.class, args);\n\t}\n\n}\n	src/main/java/com/example/test/TestApplication.java	java	779083615519455850	PROBLEM	1
779083615536231230	2025-11-19 20:40:08.617918	2025-11-19 20:40:08.617918	plugins {\n    id 'java'\n}\n\ngroup = 'com.dumva'\nversion = '1.0-SNAPSHOT'\n\nrepositories {\n    mavenCentral()\n}\n\ndependencies {\n    testImplementation platform('org.junit:junit-bom:5.10.0')\n    testImplementation 'org.junit.jupiter:junit-jupiter'\n}\n\ntest {\n    useJUnitPlatform()\n}	build.gradle	java	779083615519455850	SOLUTION	1
779083615540426002	2025-11-19 20:40:08.618178	2025-11-19 20:40:08.618178	#!/bin/sh\n\n#\n# Copyright © 2015-2021 the original authors.\n#\n# Licensed under the Apache License, Version 2.0 (the "License");\n# you may not use this file except in compliance with the License.\n# You may obtain a copy of the License at\n#\n#      https://www.apache.org/licenses/LICENSE-2.0\n#\n# Unless required by applicable law or agreed to in writing, software\n# distributed under the License is distributed on an "AS IS" BASIS,\n# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\n# See the License for the specific language governing permissions and\n# limitations under the License.\n#\n# SPDX-License-Identifier: Apache-2.0\n#\n\n##############################################################################\n#\n#   Gradle start up script for POSIX generated by Gradle.\n#\n#   Important for running:\n#\n#   (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is\n#       noncompliant, but you have some other compliant shell such as ksh or\n#       bash, then to run this script, type that shell name before the whole\n#       command line, like:\n#\n#           ksh Gradle\n#\n#       Busybox and similar reduced shells will NOT work, because this script\n#       requires all of these POSIX shell features:\n#         * functions;\n#         * expansions «$var», «${var}», «${var:-default}», «${var+SET}»,\n#           «${var#prefix}», «${var%suffix}», and «$( cmd )»;\n#         * compound commands having a testable exit status, especially «case»;\n#         * various built-in commands including «command», «set», and «ulimit».\n#\n#   Important for patching:\n#\n#   (2) This script targets any POSIX shell, so it avoids extensions provided\n#       by Bash, Ksh, etc; in particular arrays are avoided.\n#\n#       The "traditional" practice of packing multiple parameters into a\n#       space-separated string is a well documented source of bugs and security\n#       problems, so this is (mostly) avoided, by progressively accumulating\n#       options in "$@", and eventually passing that to Java.\n#\n#       Where the inherited environment variables (DEFAULT_JVM_OPTS, JAVA_OPTS,\n#       and GRADLE_OPTS) rely on word-splitting, this is performed explicitly;\n#       see the in-line comments for details.\n#\n#       There are tweaks for specific operating systems such as AIX, CygWin,\n#       Darwin, MinGW, and NonStop.\n#\n#   (3) This script is generated from the Groovy template\n#       https://github.com/gradle/gradle/blob/HEAD/platforms/jvm/plugins-application/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt\n#       within the Gradle project.\n#\n#       You can find Gradle at https://github.com/gradle/gradle/.\n#\n##############################################################################\n\n# Attempt to set APP_HOME\n\n# Resolve links: $0 may be a link\napp_path=$0\n\n# Need this for daisy-chained symlinks.\nwhile\n    APP_HOME=${app_path%"${app_path##*/}"}  # leaves a trailing /; empty if no leading path\n    [ -h "$app_path" ]\ndo\n    ls=$( ls -ld "$app_path" )\n    link=${ls#*' -> '}\n    case $link in             #(\n      /*)   app_path=$link ;; #(\n      *)    app_path=$APP_HOME$link ;;\n    esac\ndone\n\n# This is normally unused\n# shellcheck disable=SC2034\nAPP_BASE_NAME=${0##*/}\n# Discard cd standard output in case $CDPATH is set (https://github.com/gradle/gradle/issues/25036)\nAPP_HOME=$( cd -P "${APP_HOME:-./}" > /dev/null && printf '%s\\n' "$PWD" ) || exit\n\n# Use the maximum available, or set MAX_FD != -1 to use that value.\nMAX_FD=maximum\n\nwarn () {\n    echo "$*"\n} >&2\n\ndie () {\n    echo\n    echo "$*"\n    echo\n    exit 1\n} >&2\n\n# OS specific support (must be 'true' or 'false').\ncygwin=false\nmsys=false\ndarwin=false\nnonstop=false\ncase "$( uname )" in                #(\n  CYGWIN* )         cygwin=true  ;; #(\n  Darwin* )         darwin=true  ;; #(\n  MSYS* | MINGW* )  msys=true    ;; #(\n  NONSTOP* )        nonstop=true ;;\nesac\n\nCLASSPATH=$APP_HOME/gradle/wrapper/gradle-wrapper.jar\n\n\n# Determine the Java command to use to start the JVM.\nif [ -n "$JAVA_HOME" ] ; then\n    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then\n        # IBM's JDK on AIX uses strange locations for the executables\n        JAVACMD=$JAVA_HOME/jre/sh/java\n    else\n        JAVACMD=$JAVA_HOME/bin/java\n    fi\n    if [ ! -x "$JAVACMD" ] ; then\n        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME\n\nPlease set the JAVA_HOME variable in your environment to match the\nlocation of your Java installation."\n    fi\nelse\n    JAVACMD=java\n    if ! command -v java >/dev/null 2>&1\n    then\n        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.\n\nPlease set the JAVA_HOME variable in your environment to match the\nlocation of your Java installation."\n    fi\nfi\n\n# Increase the maximum file descriptors if we can.\nif ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then\n    case $MAX_FD in #(\n      max*)\n        # In POSIX sh, ulimit -H is undefined. That's why the result is checked to see if it worked.\n        # shellcheck disable=SC2039,SC3045\n        MAX_FD=$( ulimit -H -n ) ||\n            warn "Could not query maximum file descriptor limit"\n    esac\n    case $MAX_FD in  #(\n      '' | soft) :;; #(\n      *)\n        # In POSIX sh, ulimit -n is undefined. That's why the result is checked to see if it worked.\n        # shellcheck disable=SC2039,SC3045\n        ulimit -n "$MAX_FD" ||\n            warn "Could not set maximum file descriptor limit to $MAX_FD"\n    esac\nfi\n\n# Collect all arguments for the java command, stacking in reverse order:\n#   * args from the command line\n#   * the main class name\n#   * -classpath\n#   * -D...appname settings\n#   * --module-path (only if needed)\n#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and GRADLE_OPTS environment variables.\n\n# For Cygwin or MSYS, switch paths to Windows format before running java\nif "$cygwin" || "$msys" ; then\n    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )\n    CLASSPATH=$( cygpath --path --mixed "$CLASSPATH" )\n\n    JAVACMD=$( cygpath --unix "$JAVACMD" )\n\n    # Now convert the arguments - kludge to limit ourselves to /bin/sh\n    for arg do\n        if\n            case $arg in                                #(\n              -*)   false ;;                            # don't mess with options #(\n              /?*)  t=${arg#/} t=/${t%%/*}              # looks like a POSIX filepath\n                    [ -e "$t" ] ;;                      #(\n              *)    false ;;\n            esac\n        then\n            arg=$( cygpath --path --ignore --mixed "$arg" )\n        fi\n        # Roll the args list around exactly as many times as the number of\n        # args, so each arg winds up back in the position where it started, but\n        # possibly modified.\n        #\n        # NB: a `for` loop captures its iteration list before it begins, so\n        # changing the positional parameters here affects neither the number of\n        # iterations, nor the values presented in `arg`.\n        shift                   # remove old arg\n        set -- "$@" "$arg"      # push replacement arg\n    done\nfi\n\n\n# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.\nDEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'\n\n# Collect all arguments for the java command:\n#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and optsEnvironmentVar are not allowed to contain shell fragments,\n#     and any embedded shellness will be escaped.\n#   * For example: A user cannot expect ${Hostname} to be expanded, as it is an environment variable and will be\n#     treated as '${Hostname}' itself on the command line.\n\nset -- \\\n        "-Dorg.gradle.appname=$APP_BASE_NAME" \\\n        -classpath "$CLASSPATH" \\\n        org.gradle.wrapper.GradleWrapperMain \\\n        "$@"\n\n# Stop when "xargs" is not available.\nif ! command -v xargs >/dev/null 2>&1\nthen\n    die "xargs is not available"\nfi\n\n# Use "xargs" to parse quoted args.\n#\n# With -n1 it outputs one arg per line, with the quotes and backslashes removed.\n#\n# In Bash we could simply go:\n#\n#   readarray ARGS < <( xargs -n1 <<<"$var" ) &&\n#   set -- "${ARGS[@]}" "$@"\n#\n# but POSIX shell has neither arrays nor command substitution, so instead we\n# post-process each arg (as a line of input to sed) to backslash-escape any\n# character that might be a shell metacharacter, then use eval to reverse\n# that process (while maintaining the separation between arguments), and wrap\n# the whole thing up as a single "set" statement.\n#\n# This will of course break if any of these variables contains a newline or\n# an unmatched quote.\n#\n\neval "set -- $(\n        printf '%s\\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |\n        xargs -n1 |\n        sed ' s~[^-[:alnum:]+,./:=@_]~\\\\&~g; ' |\n        tr '\\n' ' '\n    )" '"$@"'\n\nexec "$JAVACMD" "$@"\n	gradlew	java	779083615519455850	SOLUTION	1
779083615540426003	2025-11-19 20:40:08.618444	2025-11-19 20:40:08.618444	@rem\r\n@rem Copyright 2015 the original author or authors.\r\n@rem\r\n@rem Licensed under the Apache License, Version 2.0 (the "License");\r\n@rem you may not use this file except in compliance with the License.\r\n@rem You may obtain a copy of the License at\r\n@rem\r\n@rem      https://www.apache.org/licenses/LICENSE-2.0\r\n@rem\r\n@rem Unless required by applicable law or agreed to in writing, software\r\n@rem distributed under the License is distributed on an "AS IS" BASIS,\r\n@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.\r\n@rem See the License for the specific language governing permissions and\r\n@rem limitations under the License.\r\n@rem\r\n@rem SPDX-License-Identifier: Apache-2.0\r\n@rem\r\n\r\n@if "%DEBUG%"=="" @echo off\r\n@rem ##########################################################################\r\n@rem\r\n@rem  Gradle startup script for Windows\r\n@rem\r\n@rem ##########################################################################\r\n\r\n@rem Set local scope for the variables with windows NT shell\r\nif "%OS%"=="Windows_NT" setlocal\r\n\r\nset DIRNAME=%~dp0\r\nif "%DIRNAME%"=="" set DIRNAME=.\r\n@rem This is normally unused\r\nset APP_BASE_NAME=%~n0\r\nset APP_HOME=%DIRNAME%\r\n\r\n@rem Resolve any "." and ".." in APP_HOME to make it shorter.\r\nfor %%i in ("%APP_HOME%") do set APP_HOME=%%~fi\r\n\r\n@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.\r\nset DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"\r\n\r\n@rem Find java.exe\r\nif defined JAVA_HOME goto findJavaFromJavaHome\r\n\r\nset JAVA_EXE=java.exe\r\n%JAVA_EXE% -version >NUL 2>&1\r\nif %ERRORLEVEL% equ 0 goto execute\r\n\r\necho. 1>&2\r\necho ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH. 1>&2\r\necho. 1>&2\r\necho Please set the JAVA_HOME variable in your environment to match the 1>&2\r\necho location of your Java installation. 1>&2\r\n\r\ngoto fail\r\n\r\n:findJavaFromJavaHome\r\nset JAVA_HOME=%JAVA_HOME:"=%\r\nset JAVA_EXE=%JAVA_HOME%/bin/java.exe\r\n\r\nif exist "%JAVA_EXE%" goto execute\r\n\r\necho. 1>&2\r\necho ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME% 1>&2\r\necho. 1>&2\r\necho Please set the JAVA_HOME variable in your environment to match the 1>&2\r\necho location of your Java installation. 1>&2\r\n\r\ngoto fail\r\n\r\n:execute\r\n@rem Setup the command line\r\n\r\nset CLASSPATH=%APP_HOME%\\gradle\\wrapper\\gradle-wrapper.jar\r\n\r\n\r\n@rem Execute Gradle\r\n"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*\r\n\r\n:end\r\n@rem End local scope for the variables with windows NT shell\r\nif %ERRORLEVEL% equ 0 goto mainEnd\r\n\r\n:fail\r\nrem Set variable GRADLE_EXIT_CONSOLE if you need the _script_ return code instead of\r\nrem the _cmd.exe /c_ return code!\r\nset EXIT_CODE=%ERRORLEVEL%\r\nif %EXIT_CODE% equ 0 set EXIT_CODE=1\r\nif not ""=="%GRADLE_EXIT_CONSOLE%" exit %EXIT_CODE%\r\nexit /b %EXIT_CODE%\r\n\r\n:mainEnd\r\nif "%OS%"=="Windows_NT" endlocal\r\n\r\n:omega\r\n	gradlew.bat	java	779083615519455850	SOLUTION	1
779083615540426004	2025-11-19 20:40:08.61867	2025-11-19 20:40:08.61867	rootProject.name = 'test'	settings.gradle	java	779083615519455850	SOLUTION	1
779083615544621617	2025-11-19 20:40:08.619169	2025-11-19 20:40:08.619169	import com.dumva.Calculator;\r\nimport org.junit.jupiter.api.BeforeEach;\r\nimport org.junit.jupiter.api.DisplayName;\r\nimport org.junit.jupiter.api.Test;\r\nimport static org.junit.jupiter.api.Assertions.*;\r\n\r\npublic class CalculatorTest {\r\n\r\n    private Calculator calculator;\r\n\r\n    @BeforeEach\r\n    void setUp() {\r\n        // 각 테스트 메서드가 실행되기 전에 새로운 Calculator 인스턴스를 생성합니다.\r\n        calculator = new Calculator();\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("덧셈 테스트: 양수")\r\n    void testAddPositiveNumbers() {\r\n        // 예상 값 (expected)과 실제 값 (actual)을 비교합니다.\r\n        assertEquals(5, calculator.add(2, 3), "2 + 3은 5여야 합니다.");\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("뺄셈 테스트: 양수")\r\n    void testSubtractPositiveNumbers() {\r\n        assertEquals(1, calculator.subtract(4, 3), "4 - 3은 1이어야 합니다.");\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("곱셈 테스트: 양수")\r\n    void testMultiplyPositiveNumbers() {\r\n        assertEquals(12, calculator.multiply(3, 4), "3 * 4는 12여야 합니다.");\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("나눗셈 테스트: 정상적인 나눗셈")\r\n    void testDivideNormal() {\r\n        // 실수 비교 시 오차 허용 범위 (델타)를 지정합니다.\r\n        assertEquals(2.5, calculator.divide(5, 2), 0.0001, "5 / 2는 2.5여야 합니다.");\r\n    }\r\n\r\n    @Test\r\n    @DisplayName("나눗셈 테스트: 0으로 나누기 시 예외 발생")\r\n    void testDivideByZero() {\r\n        // 특정 예외가 발생하는지 확인합니다.\r\n        assertThrows(IllegalArgumentException.class, () -> {\r\n            calculator.divide(10, 0);\r\n        }, "0으로 나눌 때 IllegalArgumentException이 발생해야 합니다.");\r\n    }\r\n}	src/test/java/CalculatorTest.java	java	779083615519455850	SOLUTION	1
779083615544621618	2025-11-19 20:40:08.619507	2025-11-19 20:40:08.619507	package com.dumva;\r\n\r\npublic class Calculator {\r\n\r\n    /**\r\n     * 두 수의 덧셈을 수행합니다.\r\n     * @param a 첫 번째 수\r\n     * @param b 두 번째 수\r\n     * @return 덧셈 결과\r\n     */\r\n    public int add(int a, int b) {\r\n        return a + b;\r\n    }\r\n\r\n    /**\r\n     * 두 수의 뺄셈을 수행합니다.\r\n     * @param a 첫 번째 수 (피감수)\r\n     * @param b 두 번째 수 (감수)\r\n     * @return 뺄셈 결과\r\n     */\r\n    public int subtract(int a, int b) {\r\n        return a - b;\r\n    }\r\n\r\n    /**\r\n     * 두 수의 곱셈을 수행합니다.\r\n     * @param a 첫 번째 수\r\n     * @param b 두 번째 수\r\n     * @return 곱셈 결과\r\n     */\r\n    public int multiply(int a, int b) {\r\n        return a * b;\r\n    }\r\n\r\n    /**\r\n     * 두 수의 나눗셈을 수행합니다.\r\n     * 0으로 나누려고 하면 IllegalArgumentException을 발생시킵니다.\r\n     * @param a 첫 번째 수 (피제수)\r\n     * @param b 두 번째 수 (제수)\r\n     * @return 나눗셈 결과\r\n     * @throws IllegalArgumentException 제수가 0일 경우\r\n     */\r\n    public double divide(int a, int b) {\r\n        if (b == 0) {\r\n            throw new IllegalArgumentException("0으로 나눌 수 없습니다 (Division by zero is not allowed)");\r\n        }\r\n        // 정수 나눗셈이 아닌 실수 나눗셈을 위해 double로 형 변환\r\n        return (double) a / b;\r\n    }\r\n}	src/main/java/com/dumva/Calculator.java	java	779083615519455850	SOLUTION	1
779083615544621619	2025-11-19 20:40:08.619788	2025-11-19 20:40:08.619788	package com.dumva;\n\n//TIP 코드를 <b>실행</b>하려면 <shortcut actionId="Run"/>을(를) 누르거나\n// 에디터 여백에 있는 <icon src="AllIcons.Actions.Execute"/> 아이콘을 클릭하세요.\npublic class Main {\n    public static void main(String[] args) {\n        //TIP 캐럿을 강조 표시된 텍스트에 놓고 <shortcut actionId="ShowIntentionActions"/>을(를) 누르면\n        // IntelliJ IDEA이(가) 수정을 제안하는 것을 확인할 수 있습니다.\n        System.out.printf("Hello and welcome!");\n\n        for (int i = 1; i <= 5; i++) {\n            //TIP <shortcut actionId="Debug"/>을(를) 눌러 코드 디버그를 시작하세요. 1개의 <icon src="AllIcons.Debugger.Db_set_breakpoint"/> 중단점을 설정해 드렸습니다\n            // 언제든 <shortcut actionId="ToggleLineBreakpoint"/>을(를) 눌러 중단점을 더 추가할 수 있습니다.\n            System.out.println("i = " + i);\n        }\n    }\n}	src/main/java/com/dumva/Main.java	java	779083615519455850	SOLUTION	1
\.


--
-- TOC entry 3525 (class 0 OID 16400)
-- Dependencies: 220
-- Data for Name: code_review_answers; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.code_review_answers (id, created_at, updated_at, answer, answer_number, end_line, is_core, problem_id, start_line, version) FROM stdin;
779086441880566443	2025-11-19 20:51:22.471017	2025-11-19 20:51:22.471017	SQL 인젝션 취약점: productCode를 쿼리에 직접 문자열 결합으로 삽입하고 있습니다. PreparedStatement를 사용하여 파라미터 바인딩을 적용해야 합니다.	1	19	t	779086441570187349	18	1
779086441897344951	2025-11-19 20:51:22.474228	2025-11-19 20:51:22.474228	SQL 인젝션 취약점 (INSERT): INSERT 쿼리에서도 검증되지 않은 productCode와 기타 입력 값을 문자열 결합으로 삽입하고 있습니다.	2	40	t	779086441570187349	36	1
779086441897344952	2025-11-19 20:51:22.474454	2025-11-19 20:51:22.474454	재고 동시성 제어 문제: SELECT로 재고를 확인한 뒤 UPDATE 하는 사이에 다른 트랜잭션이 동일 상품의 재고를 변경할 수 있습니다. 비관적 락(SELECT ... FOR UPDATE)이나 낙관적 락(version 컬럼), 또는 원자적 UPDATE 쿼리(예: WHERE stock >= ? AND product_code = ?)를 사용해야 합니다.	3	29	t	779086441570187349	18	1
779086441897344953	2025-11-19 20:51:22.474661	2025-11-19 20:51:22.474661	리소스 누수: Connection, Statement, ResultSet을 사용 후 close()하지 않아 리소스 누수가 발생합니다. try-with-resources(try(Connection conn = ...) { ... })를 사용하거나 finally 블록에서 명시적으로 닫아야 합니다.	4	45	f	779086441570187349	10	1
779086441897344954	2025-11-19 20:51:22.474865	2025-11-19 20:51:22.474865	DB 접속 정보 하드코딩: 데이터베이스 URL, 사용자명, 비밀번호가 코드에 하드코딩되어 있습니다. application.properties 또는 환경변수로 외부화하고 Spring DataSource를 사용하도록 리팩터링해야 합니다.	5	15	f	779086441570187349	11	1
779086702929852115	2025-11-19 20:52:24.70965	2025-11-19 20:52:24.70965	중복 체크 쿼리에 날짜 조건이 누락되었습니다. 현재는 해당 강의에 한 번이라도 출석한 적이 있는지만 확인하고 있어, 같은 날 여러 번 출석 기록이 생성됩니다. WHERE 절에 'AND DATE(check_time) = CURDATE()' 조건을 추가하여 당일 출석 여부만 확인해야 합니다.	1	17	t	779086702783050407	17	1
779086857615783364	2025-11-19 20:53:01.589223	2025-11-19 20:53:01.589223	NullPointerException 발생: extraWings가 null인 경우 (Integer) 캐스팅 시 NullPointerException이 발생합니다.	1	40	t	779086857544481700	38	1
779086967858869596	2025-11-19 20:53:27.873934	2025-11-19 20:53:27.873934	equals/hashCode 불일치: Song 클래스에서 equals()는 재정의했지만 hashCode()를 재정의하지 않았습니다. HashSet은 객체를 저장할 때 hashCode()를 사용하여 버킷을 결정하므로, equals()가 true를 반환하는 두 객체가 다른 hashCode를 가지면 중복으로 인식하지 못합니다. hashCode()를 재정의해야 합니다. 예: @Override public int hashCode() { return Objects.hash(title, artist); }	1	59	t	779086967749819402	53	1
779086967863062790	2025-11-19 20:53:27.874241	2025-11-19 20:53:27.874241	NullPointerException 위험: equals() 메서드에서 title이나 artist가 null인 경우 NullPointerException이 발생합니다. Objects.equals(this.title, other.title)를 사용하거나 null 체크를 추가해야 합니다.	2	57	f	779086967749819402	57	1
779086967863062791	2025-11-19 20:53:27.874446	2025-11-19 20:53:27.874446	null 검증 부재: Song 생성자에서 title과 artist에 대한 null 검증이 없습니다. API에서 null 값이 전달될 경우 문제가 발생할 수 있으므로, 생성자에서 Objects.requireNonNull()로 검증하거나 @NonNull 어노테이션을 사용해야 합니다.	3	51	f	779086967749819402	48	1
779087057843467494	2025-11-19 20:53:49.327687	2025-11-19 20:53:49.327687	@Transactional로 선언되어 있지 않아, 엔티티 조회(findBySpecies)와 저장(save)가 서로 다른 트랜잭션에서 수행될 가능성이 있습니다. 이는 동시성 문제뿐 아니라 데이터 일관성(Consistency) 문제를 악화시킬 수 있습니다. 반드시 @Transactional을 메서드 레벨에 추가해야 합니다.	1	78	t	779087057839275933	63	1
779087057843467495	2025-11-19 20:53:49.327883	2025-11-19 20:53:49.327883	매번 동일한 종(species)을 문자열로 조회하는 것은 비효율적입니다. 종 이름은 유니크해야 하므로, @Column(unique=true) 제약 조건을 추가하고, 존재하지 않는 경우에만 insert하도록 변경하는 것이 좋습니다. 또한 로그를 남기지 않아 동시성 문제의 추적이 어렵습니다. 포획 시점 로그(log.info)를 추가하면 문제 재현이 용이합니다.	2	25	t	779087057839275933	24	1
779087218057493776	2025-11-19 20:54:27.525784	2025-11-19 20:54:27.525784	Self-invocation 문제: createOrder() 메서드 내부에서 같은 클래스의 processPayment()를 직접 호출하고 있습니다. Spring AOP는 프록시 기반으로 동작하기 때문에 내부 메서드 호출 시 프록시를 거치지 않아 AOP가 적용되지 않습니다. 해결 방법: 1) 별도 클래스로 분리, 2) self-injection (ApplicationContext에서 자기 자신 주입), 3) AopContext.currentProxy() 사용	1	37	t	779087217927470377	29	1
779087218057493777	2025-11-19 20:54:27.525986	2025-11-19 20:54:27.525986	Around Advice에서 예외 미전파: try-catch로 예외를 잡았지만 다시 던지지(throw) 않고 있습니다. 이로 인해 예외가 발생해도 메서드가 정상 종료된 것처럼 처리되어 트랜잭션 롤백이나 상위 레이어의 예외 처리가 작동하지 않습니다. catch 블록에서 로깅 후 'throw e;'로 예외를 재전파해야 합니다.	2	72	t	779087217927470377	68	1
779087218061685873	2025-11-19 20:54:27.526202	2025-11-19 20:54:27.526202	private 메서드에 AOP 미적용: validateOrder()는 private 메서드이므로 Spring AOP(프록시 기반)가 적용되지 않습니다. Spring AOP는 public 메서드에만 적용됩니다. SecurityAspect의 @Before가 동작하지 않습니다. 메서드를 public으로 변경하거나 AspectJ 컴파일 타임 위빙을 사용해야 합니다.	3	43	f	779087217927470377	39	1
779087218061685874	2025-11-19 20:54:27.526406	2025-11-19 20:54:27.526406	private 메서드에 AOP 미적용: notifyRestaurant()는 private 메서드이므로 AOP 포인트컷에 매칭되더라도 실제로는 프록시를 통해 호출되지 않아 AOP가 적용되지 않습니다. public으로 변경하거나 별도 빈으로 분리해야 합니다.	4	55	f	779087217927470377	53	1
779087218061685875	2025-11-19 20:54:27.526616	2025-11-19 20:54:27.526616	AOP 순서 미지정: OrderLoggingAspect와 PerformanceMonitorAspect가 같은 메서드(processPayment)에 적용되는데 실행 순서가 지정되어 있지 않습니다. @Order 어노테이션을 사용하여 명시적으로 순서를 지정해야 예측 가능한 동작을 보장할 수 있습니다. 예: @Order(1), @Order(2)	5	92	f	779087217927470377	58	1
779087295769558624	2025-11-19 20:54:46.053256	2025-11-19 20:54:46.053256	try-catch로 예외 삼킴: refundPoints()에서 발생한 예외를 try-catch로 잡아서 로깅만 하고 다시 던지지 않고 있습니다. 이로 인해 트랜잭션이 롤백되지 않고 주문 취소가 계속 진행됩니다. 예외를 catch한 후 다시 throw하거나, try-catch를 제거해야 트랜잭션이 정상적으로 롤백됩니다.	1	47	t	779087295639533936	43	1
779087295769558625	2025-11-19 20:54:46.053467	2025-11-19 20:54:46.053467	Checked Exception으로 롤백 안됨: @Transactional은 기본적으로 RuntimeException과 Error만 롤백합니다. refundPoints()가 throws Exception(Checked Exception)을 던지는데, 이는 기본 설정으로는 롤백되지 않습니다. @Transactional(rollbackFor = Exception.class)로 명시하거나, RuntimeException을 사용해야 합니다.	2	64	t	779087295639533936	58	1
779087295769558626	2025-11-19 20:54:46.053653	2025-11-19 20:54:46.053653	Self-invocation과 private 메서드 문제: cancelOrder() 내부에서 같은 클래스의 private 메서드 refundPoints()를 직접 호출하고 있습니다. Spring AOP는 프록시 기반이므로 (1) 같은 클래스 내부 호출은 프록시를 거치지 않고, (2) private 메서드는 프록시 대상이 아닙니다. 따라서 refundPoints()의 @Transactional이 전혀 작동하지 않습니다. refundPoints를 별도 Service로 분리하고 public으로 변경해야 합니다.	3	64	t	779087295639533936	58	1
779087530336008782	2025-11-19 20:55:41.978268	2025-11-19 20:55:41.978268	비즈니스 검증에 Checked Exception 사용: 이메일 형식 검증은 사용자 입력 오류로 인한 정상적인 흐름이지, 예외적인 상황이 아닙니다. Exception(Checked Exception)을 사용하면 호출하는 모든 메서드에서 throws를 선언하거나 try-catch로 감싸야 하므로 코드가 복잡해집니다. 비즈니스 로직 검증 실패는 IllegalArgumentException 같은 RuntimeException을 사용해야 합니다.	1	53	t	779087530197595616	50	1
779087530336008783	2025-11-19 20:55:41.978468	2025-11-19 20:55:41.978468	잘못된 예외 처리 - 기본값 반환: MalformedURLException이 발생했을 때 true를 반환하고 있습니다. URL이 잘못되었다는 것은 코드에 버그가 있다는 의미인데, 이를 무시하고 이메일을 유효한 것으로 처리하면 시스템 오류를 감춥니다. 이런 경우는 RuntimeException으로 래핑해서 다시 던져야 합니다. 예: throw new IllegalStateException("API URL 설정 오류", e);	2	79	t	779087530197595616	76	1
779087530336008784	2025-11-19 20:55:41.978647	2025-11-19 20:55:41.978647	네트워크 오류 시 잘못된 기본값 반환: IOException이 발생했을 때(API 서버 다운, 타임아웃 등) true를 반환하여 이메일을 유효한 것으로 처리하고 있습니다. 외부 시스템 장애 시 잘못된 회원가입이 진행될 수 있습니다. 재시도 로직을 추가하거나, false를 반환하거나, 예외를 상위로 전파하여 사용자에게 재시도를 요청해야 합니다.	3	83	t	779087530197595616	80	1
779088138145184151	2025-11-19 20:58:06.891207	2025-11-19 20:58:06.891207	ServiceA와 ServiceB가 서로 생성자 주입으로 의존하고 있어 스프링 컨텍스트 초기화 시 순환 참조(circular dependency) 예외가 발생합니다. 스프링은 ServiceA를 생성하려면 ServiceB가 필요하고, ServiceB를 생성하려면 다시 ServiceA가 필요하기 때문에 양쪽 빈을 동시에 완성할 수 없습니다. 따라서 'BeanCurrentlyInCreationException'이 발생하며 애플리케이션이 기동되지 않습니다.	1	53	t	779088138136793801	36	1
779088381351901145	2025-11-19 20:59:04.876594	2025-11-19 20:59:04.876594	Singleton Bean에 상태 저장: CartService는 @Service로 등록되어 기본적으로 Singleton 스코프입니다. cartItems 필드가 인스턴스 변수로 선언되어 있어 모든 사용자가 하나의 List를 공유하게 됩니다. A 사용자가 추가한 상품이 B 사용자에게도 보이는 심각한 보안 문제가 발생합니다. 해결 방법: 1) HttpSession에 저장, 2) 사용자별 Map<userId, List<CartItem>> 구조 사용, 3) DB에 저장	1	32	t	779088381268013232	32	1
779088381351901146	2025-11-19 20:59:04.87683	2025-11-19 20:59:04.87683	DTO에 Setter 메서드 없음: CartItem 클래스에 Getter만 있고 Setter가 없습니다. Spring의 Jackson 라이브러리가 @RequestBody로 JSON을 역직렬화할 때 Setter를 사용하므로, Setter가 없으면 모든 필드가 null로 초기화됩니다. 해결 방법: 1) Setter 추가, 2) @JsonProperty 사용, 3) Lombok의 @Setter 사용, 4) 생성자 기반 역직렬화(@JsonCreator)	2	55	t	779088381268013232	48	1
779088941857714937	2025-11-19 21:01:18.511453	2025-11-19 21:01:18.511453	plantRepository.save(plant) 호출 후 반환된 영속 엔티티를 사용하지 않고 원본 plant 객체를 계속 사용하고 있습니다. save() 이후 DB에서 생성된 ID는 반환된 객체에만 할당되므로, 원본 plant의 id는 여전히 null입니다. 두 번째 save()는 id가 null인 객체를 새로운 엔티티로 인식하여 INSERT를 실행하므로 데이터가 중복 생성되고, nickname은 첫 번째 레코드에 저장되지 않습니다. 올바른 방법: plant = plantRepository.save(plant); 로 반환값을 받아야 합니다.	1	44	t	779088941765442387	38	1
779089119310331659	2025-11-19 21:02:00.819246	2025-11-19 21:02:00.819246	비동기 메서드에서 트랜잭션 전파(core): @Async 메서드는 별도의 스레드 풀에서 실행되기 때문에, 호출한 트랜잭션 컨텍스트가 전파되지 않습니다. 즉, processLaundry()에서 시작된 트랜잭션은 sendCompletionNotification()에 전달되지 않으며, LaundryOrder 엔티티는 detached 상태로 DB와 연결이 끊긴 상태입니다. 결과적으로 save() 호출이 무시되거나 예외 없이 반영되지 않을 수 있습니다. 해결책: 1) 비동기 작업에서는 트랜잭션이 새로 열리도록 명시적으로 관리하거나, 2) 알림과 상태 변경을 분리하여 상태 변경은 동기적으로 완료 후 큐에 이벤트만 전달하도록 설계해야 합니다.	1	99	t	779089119239028021	79	1
779089119310331660	2025-11-19 21:02:00.819443	2025-11-19 21:02:00.819443	잘못된 엔티티 전달: @Async 메서드에 전달된 LaundryOrder 엔티티는 원래 트랜잭션의 영속성 컨텍스트에 속해 있으므로, 비동기 스레드에서는 이미 detached 상태입니다. 이를 그대로 save()하면 merge 동작이 예상치 못하게 수행되거나, 변경이 반영되지 않을 수 있습니다. 반드시 id 기반으로 다시 조회한 후 수정해야 합니다.	2	99	f	779089119239028021	79	1
779089119310331661	2025-11-19 21:02:00.819648	2025-11-19 21:02:00.819648	로깅 및 예외 처리 부재: NotificationService.sendCompletionNotification() 내부에서 예외가 발생해도 별도의 try-catch나 로깅이 없어 알림 실패를 추적할 수 없습니다. @Async 메서드의 예외는 호출자에게 전파되지 않으므로, 별도 예외 핸들러나 AsyncUncaughtExceptionHandler를 등록해야 합니다.	3	99	f	779089119239028021	79	1
779089273752991336	2025-11-19 21:02:37.641571	2025-11-19 21:02:37.641571	스레드 안전하지 않은 자료구조 사용: 다중 스레드 환경에서 static ArrayList를 공유하면, 동시에 add()나 sort() 수행 시 ConcurrentModificationException이 발생하거나 데이터 무결성이 깨질 수 있습니다. 해결 방안: ConcurrentLinkedQueue 또는 synchronized 블록, 혹은 DB 기반 트랜잭션 관리로 전환해야 합니다.	1	32	t	779089273685883561	25	1
779089273752991337	2025-11-19 21:02:37.641765	2025-11-19 21:02:37.641765	정렬 방식 부적절: 예약 순서 관리라면 Collections.sort()로 이름순 정렬하는 것이 아닌, 예약 시간 기준으로 정렬해야 합니다. 현재 구현은 사전순으로 섞여 예약 순서가 왜곡됩니다.	2	23	f	779089273685883561	23	1
779089375779435032	2025-11-19 21:03:01.967026	2025-11-19 21:03:01.967026	비효율적인 자료구조 사용: List를 이용해 단어의 빈도를 계산하고 있어, 각 단어마다 contains() 및 frequency() 호출 시 O(N) 탐색이 일어나 전체 시간복잡도가 O(N^2) 이상이 됩니다. 데이터가 많아질수록 매우 느려집니다. Map<String, Integer>를 사용해 단어 빈도를 누적 관리해야 합니다.	1	26	t	779089375687161320	15	1
779089375783631508	2025-11-19 21:03:01.967262	2025-11-19 21:03:01.967262	잘못된 빈도 계산 방식: 단어가 중복될 때 리스트에 같은 단어를 또 추가하고 있어, 불필요한 메모리 낭비가 발생하고 중복 데이터로 인해 정확도가 떨어질 수 있습니다. 단어별 카운트를 map.put(word, map.getOrDefault(word, 0) + 1) 형태로 관리하는 것이 올바릅니다.	2	23	f	779089375687161320	19	1
779089470340019109	2025-11-19 21:03:24.511184	2025-11-19 21:03:24.511184	Stack을 사용해 push/pop으로 처리했기 때문에 LIFO 방식으로 문서가 출력되어, 등록 순서(FIFO)와 반대로 나옵니다. 해결책: Queue 인터페이스, 예: LinkedList나 ArrayDeque를 사용해야 합니다.	1	29	t	779089470285494501	7	1
779089470340019110	2025-11-19 21:03:24.511375	2025-11-19 21:03:24.511375	멀티스레드 환경에서 concurrent submit 시 순서 꼬임 및 경쟁 조건 발생 가능	2	29	f	779089470285494501	7	1
779089470356799087	2025-11-19 21:03:24.515359	2025-11-19 21:03:24.515359	processAll()에서 pop() 사용 → 작업 누락/뒤집힘 가능	3	29	f	779089470285494501	7	1
779089470360992459	2025-11-19 21:03:24.516258	2025-11-19 21:03:24.516258	ArrayList에 pop 결과를 add하면 원본 순서가 뒤집혀 결과 확인 시 혼란 가능	4	29	f	779089470285494501	7	1
779089470360992460	2025-11-19 21:03:24.51654	2025-11-19 21:03:24.51654	Queue 인터페이스를 사용해 코드 재사용성과 구현체 변경 가능성을 확보하는 것이 좋습니다.	5	29	f	779089470285494501	7	1
779089595577744464	2025-11-19 21:03:54.370473	2025-11-19 21:03:54.370473	new String(id)로 객체를 매번 생성하면 HashSet에서 중복 체크가 실패합니다. String 자체를 그대로 add해야 합니다.	1	28	t	779089595477080360	7	1
779089595577744465	2025-11-19 21:03:54.37067	2025-11-19 21:03:54.37067	HashSet은 저장 순서를 보장하지 않으므로, getSortedMembers() 호출 시 순서 예측 불가	2	28	f	779089595477080360	7	1
779089595577744466	2025-11-19 21:03:54.370875	2025-11-19 21:03:54.370875	멀티스레드 환경에서 동시 add 시 ConcurrentModificationException 발생 가능	3	28	f	779089595477080360	7	1
779089595581936914	2025-11-19 21:03:54.371051	2025-11-19 21:03:54.371051	getSortedMembers() 호출 시 매번 새로운 ArrayList 생성 → 성능 저하 가능	4	28	f	779089595477080360	7	1
779089595594521410	2025-11-19 21:03:54.374559	2025-11-19 21:03:54.374559	중복 방지 로직이 HashSet에 의존하므로, ID 대소문자 구분 정책 등 명확히 정의 필요	5	28	f	779089595477080360	7	1
779160304863800593	2025-11-20 01:44:52.778794	2025-11-20 01:44:52.778794	스레드 안전하지 않은 자료구조 사용: 다중 스레드 환경에서 static ArrayList를 공유하면, 동시에 add()나 sort() 수행 시 ConcurrentModificationException이 발생하거나 데이터 무결성이 깨질 수 있습니다. 해결 방안: ConcurrentLinkedQueue 또는 synchronized 블록, 혹은 DB 기반 트랜잭션 관리로 전환해야 합니다.	1	32	t	779160304444369081	25	1
\.


--
-- TOC entry 3526 (class 0 OID 16417)
-- Dependencies: 221
-- Data for Name: code_review_problem; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.code_review_problem (id, created_at, updated_at, content, correct_count, language, problem_id, version) FROM stdin;
779086441855400992	2025-11-19 20:51:22.465868	2025-11-19 20:51:22.465868	```java\npackage com.shop.controller;\n\nimport org.springframework.web.bind.annotation.*;\nimport java.sql.*;\n\n@RestController\n@RequestMapping("/api")\npublic class OrderController {\n    \n    @PostMapping("/order")\n    public String createOrder(@RequestBody OrderRequest request) {\n        try {\n            Connection conn = DriverManager.getConnection(\n                "jdbc:mysql://localhost:3306/shop",\n                "root",\n                "admin123"\n            );\n            \n            conn.setAutoCommit(false);\n            \n            Statement stmt = conn.createStatement();\n            \n            String query1 = "SELECT stock, id FROM products WHERE product_code = '" \n                          + request.getProductCode() + "'";\n            ResultSet rs = stmt.executeQuery(query1);\n            \n            if (!rs.next()) {\n                conn.rollback();\n                return "{\\"status\\":\\"error\\", \\"message\\":\\"상품을 찾을 수 없습니다\\"}";\n            }\n            \n            int stock = rs.getInt("stock");\n            int productId = rs.getInt("id");\n            \n            if (stock >= request.getQuantity()) {\n                int newStock = stock - request.getQuantity();\n                String query2 = "UPDATE products SET stock = " + newStock \n                              + " WHERE id = " + productId;\n                stmt.executeUpdate(query2);\n                \n                String query3 = "INSERT INTO orders (user_id, product_id, quantity, product_code) VALUES (" \n                              + request.getUserId() + ", " \n                              + productId + ", " \n                              + request.getQuantity() + ", '"\n                              + request.getProductCode() + "')";\n                stmt.executeUpdate(query3);\n                \n                conn.commit();\n                return "{\\"status\\":\\"success\\"}";\n            } else {\n                conn.rollback();\n                return "{\\"status\\":\\"error\\", \\"message\\":\\"재고 부족\\"}";\n            }\n            \n        } catch (SQLException e) {\n            e.printStackTrace();\n            return "{\\"status\\":\\"error\\", \\"message\\":\\"데이터베이스 오류\\"}";\n        }\n    }\n}\n\nclass OrderRequest {\n    private int userId;\n    private String productCode;\n    private int quantity;\n    \n    public int getUserId() { return userId; }\n    public String getProductCode() { return productCode; }\n    public int getQuantity() { return quantity; }\n}\n```	3	JAVA	779086441570187349	1
779086702917271379	2025-11-19 20:52:24.707066	2025-11-19 20:52:24.707066	package com.univ.attendance;\n\nimport org.springframework.beans.factory.annotation.Autowired;\nimport org.springframework.web.bind.annotation.*;\nimport javax.sql.DataSource;\nimport java.sql.*;\n\n@RestController\n@RequestMapping("/api")\npublic class AttendanceController {\n\n    @Autowired\n    private DataSource dataSource;\n\n    @PostMapping("/checkin")\n    public String checkIn(@RequestBody AttendanceRequest request) {\n        String checkSql = "SELECT COUNT(*) FROM attendance WHERE student_id = ? AND lecture_id = ?";\n        String insertSql = "INSERT INTO attendance (student_id, lecture_id, check_time) VALUES (?, ?, NOW())";\n        \n        try (Connection conn = dataSource.getConnection()) {\n            conn.setAutoCommit(false);\n            \n            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {\n                ps.setInt(1, request.getStudentId());\n                ps.setInt(2, request.getLectureId());\n                \n                try (ResultSet rs = ps.executeQuery()) {\n                    if (rs.next() && rs.getInt(1) > 0) {\n                        conn.rollback();\n                        return "{\\"status\\":\\"error\\", \\"message\\":\\"이미 출석 처리되었습니다\\"}";\n                    }\n                }\n            }\n            \n            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {\n                ps.setInt(1, request.getStudentId());\n                ps.setInt(2, request.getLectureId());\n                ps.executeUpdate();\n            }\n            \n            conn.commit();\n            return "{\\"status\\":\\"success\\", \\"message\\":\\"출석 완료\\"}";\n            \n        } catch (SQLException e) {\n            e.printStackTrace();\n            return "{\\"status\\":\\"error\\", \\"message\\":\\"DB 오류\\"}";\n        }\n    }\n}\n\nclass AttendanceRequest {\n    private int studentId;\n    private int lectureId;\n\n    public int getStudentId() { return studentId; }\n    public int getLectureId() { return lectureId; }\n}	1	java	779086702783050407	1
779086857611588766	2025-11-19 20:53:01.588737	2025-11-19 20:53:01.588737	package com.heaven.service;\n\nimport org.springframework.stereotype.Service;\nimport org.springframework.web.bind.annotation.*;\nimport java.util.*;\n\n@RestController\n@RequestMapping("/api/angels")\npublic class AngelController {\n    \n    private final AngelService angelService;\n    \n    public AngelController(AngelService angelService) {\n        this.angelService = angelService;\n    }\n    \n    @PostMapping("/profile/update")\n    public Map<String, Object> updateAngelProfile(@RequestBody Map<String, Object> profileData) {\n        return angelService.updateProfile(profileData);\n    }\n}\n\n@Service\nclass AngelService {\n    \n    private final LegacyAngelSystemClient legacyClient;\n    \n    public AngelService(LegacyAngelSystemClient legacyClient) {\n        this.legacyClient = legacyClient;\n    }\n    \n    public Map<String, Object> updateProfile(Map<String, Object> profileData) {\n        String angelId = (String) profileData.get("angelId");\n        \n        Map<String, Object> legacyData = legacyClient.getAngelWingInfo(angelId);\n        \n        int totalWings = 0;\n        totalWings += (Integer) legacyData.get("leftWing");\n        totalWings += (Integer) legacyData.get("rightWing");\n        totalWings += (Integer) legacyData.get("extraWings"); // 문제 지점\n        \n        String grade = totalWings >= 6 ? "Seraphim" : \n                       totalWings >= 4 ? "Cherubim" : \n                       totalWings >= 2 ? "Guardian" : "Trainee";\n        \n        Map<String, Object> result = new HashMap<>();\n        result.put("angelId", angelId);\n        result.put("totalWings", totalWings);\n        result.put("grade", grade);\n        return result;\n    }\n}\n\n@Component\nclass LegacyAngelSystemClient {\n    public Map<String, Object> getAngelWingInfo(String angelId) {\n        Map<String, Object> response = new HashMap<>();\n        response.put("leftWing", 1);\n        response.put("rightWing", 1);\n        response.put("extraWings", null);\n        return response;\n    }\n}	1	java	779086857544481700	1
779086967858869595	2025-11-19 20:53:27.873526	2025-11-19 20:53:27.873526	package com.music.playlist;\n\nimport org.springframework.stereotype.Service;\nimport org.springframework.web.bind.annotation.*;\nimport java.util.*;\n\n@RestController\n@RequestMapping("/api/playlist")\npublic class PlaylistController {\n    \n    private final PlaylistService playlistService;\n    \n    public PlaylistController(PlaylistService playlistService) {\n        this.playlistService = playlistService;\n    }\n    \n    @PostMapping("/create")\n    public Map<String, Object> createPlaylist(@RequestBody PlaylistRequest request) {\n        return playlistService.createPlaylist(request.getSongs());\n    }\n}\n\n@Service\nclass PlaylistService {\n    \n    public Map<String, Object> createPlaylist(List<Map<String, Object>> songDataList) {\n        Set<Song> uniqueSongs = new HashSet<>();\n        \n        for (Map<String, Object> data : songDataList) {\n            Song song = new Song(\n                (String) data.get("title"),\n                (String) data.get("artist")\n            );\n            uniqueSongs.add(song);\n        }\n        \n        Map<String, Object> result = new HashMap<>();\n        result.put("totalSongs", uniqueSongs.size());\n        result.put("songs", new ArrayList<>(uniqueSongs));\n        return result;\n    }\n}\n\nclass Song {\n    private String title;\n    private String artist;\n    \n    public Song(String title, String artist) {\n        this.title = title;\n        this.artist = artist;\n    }\n    \n    @Override\n    public boolean equals(Object obj) {\n        if (this == obj) return true;\n        if (!(obj instanceof Song)) return false;\n        Song other = (Song) obj;\n        return this.title.equals(other.title) && this.artist.equals(other.artist);\n    }\n    \n    public String getTitle() { return title; }\n    public String getArtist() { return artist; }\n}\n\nclass PlaylistRequest {\n    private List<Map<String, Object>> songs;\n    \n    public List<Map<String, Object>> getSongs() { return songs; }\n}	3	java	779086967749819402	1
779087057843467493	2025-11-19 20:53:49.327342	2025-11-19 20:53:49.327342	package com.example.zoo;\r\n\r\nimport org.springframework.boot.SpringApplication;\r\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\r\nimport org.springframework.stereotype.*;\r\nimport org.springframework.web.bind.annotation.*;\r\nimport org.springframework.data.jpa.repository.*;\r\nimport javax.persistence.*;\r\nimport java.util.Optional;\r\n\r\n@SpringBootApplication\r\npublic class ZooApplication {\r\n    public static void main(String[] args) {\r\n        SpringApplication.run(ZooApplication.class, args);\r\n    }\r\n}\r\n\r\n@Entity\r\nclass Animal {\r\n    @Id\r\n    @GeneratedValue(strategy = GenerationType.IDENTITY)\r\n    private Long id;\r\n\r\n    private String species;\r\n    private int captureCount;\r\n\r\n    public Long getId() { return id; }\r\n    public String getSpecies() { return species; }\r\n    public void setSpecies(String species) { this.species = species; }\r\n    public int getCaptureCount() { return captureCount; }\r\n    public void setCaptureCount(int captureCount) { this.captureCount = captureCount; }\r\n}\r\n\r\ninterface AnimalRepository extends JpaRepository<Animal, Long> {\r\n    Optional<Animal> findBySpecies(String species);\r\n}\r\n\r\n@RestController\r\n@RequestMapping("/api/animals")\r\nclass AnimalController {\r\n\r\n    private final AnimalService animalService;\r\n\r\n    public AnimalController(AnimalService animalService) {\r\n        this.animalService = animalService;\r\n    }\r\n\r\n    @PostMapping("/capture")\r\n    public String captureAnimal(@RequestParam String species) {\r\n        return animalService.capture(species);\r\n    }\r\n}\r\n\r\n@Service\r\nclass AnimalService {\r\n\r\n    private final AnimalRepository animalRepository;\r\n\r\n    public AnimalService(AnimalRepository animalRepository) {\r\n        this.animalRepository = animalRepository;\r\n    }\r\n\r\n    public String capture(String species) {\r\n        Animal animal = animalRepository.findBySpecies(species)\r\n                .orElseGet(() -> {\r\n                    Animal newAnimal = new Animal();\r\n                    newAnimal.setSpecies(species);\r\n                    newAnimal.setCaptureCount(0);\r\n                    return animalRepository.save(newAnimal);\r\n                });\r\n\r\n        int count = animal.getCaptureCount();\r\n        animal.setCaptureCount(count + 1);\r\n        animalRepository.save(animal);\r\n\r\n        return species + " 포획 횟수: " + animal.getCaptureCount();\r\n    }\r\n}\r\n	2	java	779087057839275933	1
779087218057493775	2025-11-19 20:54:27.525429	2025-11-19 20:54:27.525429	package com.delivery.order;\n\nimport org.aspectj.lang.ProceedingJoinPoint;\nimport org.aspectj.lang.annotation.*;\nimport org.springframework.stereotype.Component;\nimport org.springframework.stereotype.Service;\nimport org.springframework.web.bind.annotation.*;\nimport java.util.*;\n\n@RestController\n@RequestMapping("/api/orders")\npublic class OrderController {\n    \n    private final OrderService orderService;\n    \n    public OrderController(OrderService orderService) {\n        this.orderService = orderService;\n    }\n    \n    @PostMapping("/create")\n    public Map<String, Object> createOrder(@RequestBody OrderRequest request) {\n        return orderService.createOrder(request);\n    }\n}\n\n@Service\nclass OrderService {\n    \n    public Map<String, Object> createOrder(OrderRequest request) {\n        validateOrder(request);\n        \n        Map<String, Object> order = processPayment(request);\n        \n        notifyRestaurant(order);\n        \n        return order;\n    }\n    \n    private void validateOrder(OrderRequest request) {\n        if (request.getItems() == null || request.getItems().isEmpty()) {\n            throw new IllegalArgumentException("주문 항목이 없습니다");\n        }\n    }\n    \n    public Map<String, Object> processPayment(OrderRequest request) {\n        Map<String, Object> order = new HashMap<>();\n        order.put("orderId", UUID.randomUUID().toString());\n        order.put("amount", request.getTotalAmount());\n        order.put("status", "PAID");\n        return order;\n    }\n    \n    private void notifyRestaurant(Map<String, Object> order) {\n        System.out.println("식당에 주문 알림: " + order.get("orderId"));\n    }\n}\n\n@Aspect\n@Component\nclass OrderLoggingAspect {\n    \n    @Around("execution(* com.delivery.order.OrderService.*(..))")\n    public Object logOrderMethods(ProceedingJoinPoint joinPoint) {\n        String methodName = joinPoint.getSignature().getName();\n        System.out.println("[LOG] 메서드 시작: " + methodName);\n        \n        Object result = null;\n        try {\n            result = joinPoint.proceed();\n        } catch (Throwable e) {\n            System.out.println("[LOG] 예외 발생: " + e.getMessage());\n        }\n        \n        System.out.println("[LOG] 메서드 종료: " + methodName);\n        return result;\n    }\n}\n\n@Aspect\n@Component\nclass PerformanceMonitorAspect {\n    \n    @Around("execution(* com.delivery.order.OrderService.processPayment(..))")\n    public Object measurePerformance(ProceedingJoinPoint joinPoint) throws Throwable {\n        long startTime = System.currentTimeMillis();\n        \n        Object result = joinPoint.proceed();\n        \n        long endTime = System.currentTimeMillis();\n        System.out.println("[PERF] 결제 처리 시간: " + (endTime - startTime) + "ms");\n        \n        return result;\n    }\n}\n\n@Aspect\n@Component  \nclass SecurityAspect {\n    \n    @Before("execution(* com.delivery.order.OrderService.validateOrder(..))")\n    public void checkSecurity() {\n        System.out.println("[SECURITY] 보안 검증 수행");\n    }\n}\n\nclass OrderRequest {\n    private List<String> items;\n    private int totalAmount;\n    \n    public List<String> getItems() { return items; }\n    public int getTotalAmount() { return totalAmount; }\n}	5	java	779087217927470377	1
779087295765363090	2025-11-19 20:54:46.052807	2025-11-19 20:54:46.052807	package com.shop.order;\n\nimport org.springframework.stereotype.Service;\nimport org.springframework.transaction.annotation.Transactional;\nimport org.springframework.web.bind.annotation.*;\nimport java.util.*;\n\n@RestController\n@RequestMapping("/api/orders")\npublic class OrderController {\n    \n    private final OrderService orderService;\n    \n    public OrderController(OrderService orderService) {\n        this.orderService = orderService;\n    }\n    \n    @PostMapping("/{orderId}/cancel")\n    public Map<String, Object> cancelOrder(@PathVariable String orderId) throws Exception {\n        return orderService.cancelOrder(orderId);\n    }\n}\n\n@Service\nclass OrderService {\n    \n    private final OrderRepository orderRepository;\n    private final PointService pointService;\n    \n    public OrderService(OrderRepository orderRepository, PointService pointService) {\n        this.orderRepository = orderRepository;\n        this.pointService = pointService;\n    }\n    \n    @Transactional\n    public Map<String, Object> cancelOrder(String orderId) throws Exception {\n        Order order = orderRepository.findById(orderId);\n        \n        if (order.getStatus().equals("CANCELLED")) {\n            throw new IllegalStateException("이미 취소된 주문입니다");\n        }\n        \n        try {\n            refundPoints(order.getUserId(), order.getUsedPoints());\n        } catch (Exception e) {\n            System.out.println("포인트 환불 실패: " + e.getMessage());\n        }\n        \n        order.setStatus("CANCELLED");\n        orderRepository.save(order);\n        \n        Map<String, Object> result = new HashMap<>();\n        result.put("orderId", orderId);\n        result.put("status", "CANCELLED");\n        return result;\n    }\n    \n    @Transactional\n    private void refundPoints(String userId, int points) throws Exception {\n        if (points > 10000) {\n            throw new Exception("환불 포인트가 너무 많습니다");\n        }\n        pointService.addPoints(userId, points);\n    }\n}\n\n@Service\nclass PointService {\n    \n    private final PointRepository pointRepository;\n    \n    public PointService(PointRepository pointRepository) {\n        this.pointRepository = pointRepository;\n    }\n    \n    @Transactional\n    public void addPoints(String userId, int points) {\n        UserPoint userPoint = pointRepository.findByUserId(userId);\n        userPoint.setPoints(userPoint.getPoints() + points);\n        pointRepository.save(userPoint);\n    }\n}\n\ninterface OrderRepository {\n    Order findById(String orderId);\n    void save(Order order);\n}\n\ninterface PointRepository {\n    UserPoint findByUserId(String userId);\n    void save(UserPoint userPoint);\n}\n\nclass Order {\n    private String orderId;\n    private String userId;\n    private String status;\n    private int usedPoints;\n    \n    public String getStatus() { return status; }\n    public void setStatus(String status) { this.status = status; }\n    public String getUserId() { return userId; }\n    public int getUsedPoints() { return usedPoints; }\n}\n\nclass UserPoint {\n    private String userId;\n    private int points;\n    \n    public int getPoints() { return points; }\n    public void setPoints(int points) { this.points = points; }\n}	3	java	779087295639533936	1
779087530331813396	2025-11-19 20:55:41.977856	2025-11-19 20:55:41.977856	package com.shop.user;\n\nimport org.springframework.stereotype.Service;\nimport org.springframework.web.bind.annotation.*;\nimport java.io.*;\nimport java.net.*;\nimport java.util.*;\n\n@RestController\n@RequestMapping("/api/users")\npublic class UserController {\n    \n    private final UserService userService;\n    \n    public UserController(UserService userService) {\n        this.userService = userService;\n    }\n    \n    @PostMapping("/register")\n    public Map<String, Object> registerUser(@RequestBody UserRequest request) throws Exception {\n        return userService.register(request);\n    }\n}\n\n@Service\nclass UserService {\n    \n    private final ExternalEmailValidator emailValidator;\n    \n    public UserService(ExternalEmailValidator emailValidator) {\n        this.emailValidator = emailValidator;\n    }\n    \n    public Map<String, Object> register(UserRequest request) throws Exception {\n        validateEmail(request.getEmail());\n        \n        boolean isValidEmail = emailValidator.checkEmail(request.getEmail());\n        \n        if (!isValidEmail) {\n            throw new IllegalArgumentException("유효하지 않은 이메일입니다");\n        }\n        \n        Map<String, Object> result = new HashMap<>();\n        result.put("userId", UUID.randomUUID().toString());\n        result.put("email", request.getEmail());\n        result.put("status", "registered");\n        return result;\n    }\n    \n    private void validateEmail(String email) throws Exception {\n        if (email == null || !email.contains("@")) {\n            throw new Exception("이메일 형식이 올바르지 않습니다");\n        }\n    }\n}\n\n@Service\nclass ExternalEmailValidator {\n    \n    public boolean checkEmail(String email) {\n        try {\n            URL url = new URL("https://email-validator-api.com/validate?email=" + email);\n            HttpURLConnection conn = (HttpURLConnection) url.openConnection();\n            conn.setConnectTimeout(3000);\n            \n            BufferedReader reader = new BufferedReader(\n                new InputStreamReader(conn.getInputStream())\n            );\n            \n            String response = reader.readLine();\n            reader.close();\n            conn.disconnect();\n            \n            return response.contains("valid");\n            \n        } catch (MalformedURLException e) {\n            System.out.println("잘못된 URL: " + e.getMessage());\n            return true;\n        } catch (IOException e) {\n            System.out.println("네트워크 오류: " + e.getMessage());\n            return true;\n        }\n    }\n}\n\nclass UserRequest {\n    private String email;\n    private String password;\n    \n    public String getEmail() { return email; }\n    public String getPassword() { return password; }\n}	3	java	779087530197595616	1
779088138140987625	2025-11-19 20:58:06.89085	2025-11-19 20:58:06.89085	package com.example.garden;\r\n\r\nimport org.springframework.boot.SpringApplication;\r\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\r\nimport org.springframework.stereotype.Service;\r\nimport org.springframework.web.bind.annotation.*;\r\n\r\n@SpringBootApplication\r\npublic class GardenApplication {\r\n    public static void main(String[] args) {\r\n        SpringApplication.run(GardenApplication.class, args);\r\n    }\r\n}\r\n\r\n@RestController\r\n@RequestMapping("/api/plants")\r\nclass PlantController {\r\n\r\n    private final GrowthService growthService;\r\n\r\n    public PlantController(GrowthService growthService) {\r\n        this.growthService = growthService;\r\n    }\r\n\r\n    @PostMapping("/grow")\r\n    public String recordGrowth(@RequestParam Long plantId) {\r\n        return growthService.recordGrowth(plantId);\r\n    }\r\n}\r\n\r\n@Service\r\nclass GrowthService {\r\n\r\n    private final WateringService wateringService;\r\n\r\n    public GrowthService(WateringService wateringService) {\r\n        this.wateringService = wateringService;\r\n    }\r\n\r\n    public String recordGrowth(Long plantId) {\r\n        return "Plant " + plantId + " growth recorded. " + wateringService.updateWateringSchedule(plantId);\r\n    }\r\n}\r\n\r\n@Service\r\nclass WateringService {\r\n\r\n    private final GrowthService growthService;\r\n\r\n    public WateringService(GrowthService growthService) {\r\n        this.growthService = growthService;\r\n    }\r\n\r\n    public String updateWateringSchedule(Long plantId) {\r\n        return "Watering schedule updated for plant " + plantId + ". " + growthService.toString();\r\n    }\r\n}\r\n	1	java	779088138136793801	1
779088381351901144	2025-11-19 20:59:04.876261	2025-11-19 20:59:04.876261	package com.shop.cart;\n\nimport org.springframework.stereotype.Service;\nimport org.springframework.web.bind.annotation.*;\nimport java.util.*;\n\n@RestController\n@RequestMapping("/api/cart")\npublic class CartController {\n    \n    private final CartService cartService;\n    \n    public CartController(CartService cartService) {\n        this.cartService = cartService;\n    }\n    \n    @PostMapping("/add")\n    public Map<String, Object> addToCart(@RequestBody CartItem item) {\n        return cartService.addItem(item);\n    }\n    \n    @GetMapping("/items")\n    public List<CartItem> getCartItems() {\n        return cartService.getItems();\n    }\n}\n\n@Service\nclass CartService {\n    \n    private List<CartItem> cartItems = new ArrayList<>();\n    \n    public Map<String, Object> addItem(CartItem item) {\n        cartItems.add(item);\n        \n        Map<String, Object> result = new HashMap<>();\n        result.put("totalItems", cartItems.size());\n        result.put("item", item);\n        return result;\n    }\n    \n    public List<CartItem> getItems() {\n        return cartItems;\n    }\n}\n\nclass CartItem {\n    private String productId;\n    private String productName;\n    private int quantity;\n    \n    public String getProductId() { return productId; }\n    public String getProductName() { return productName; }\n    public int getQuantity() { return quantity; }\n}	0	java	779088381268013232	1
779088941853522803	2025-11-19 21:01:18.511066	2025-11-19 21:01:18.511066	```java\npackage com.garden.plant;\n\nimport org.springframework.stereotype.Service;\nimport org.springframework.web.bind.annotation.*;\nimport javax.persistence.*;\nimport java.util.*;\n\n@RestController\n@RequestMapping("/api/plants")\npublic class PlantController {\n    \n    private final PlantService plantService;\n    \n    public PlantController(PlantService plantService) {\n        this.plantService = plantService;\n    }\n    \n    @PostMapping("/register")\n    public Plant registerPlant(@RequestBody PlantRequest request) {\n        return plantService.registerPlant(request);\n    }\n}\n\n@Service\nclass PlantService {\n    \n    private final PlantRepository plantRepository;\n    \n    public PlantService(PlantRepository plantRepository) {\n        this.plantRepository = plantRepository;\n    }\n    \n    public Plant registerPlant(PlantRequest request) {\n        Plant plant = new Plant();\n        plant.setName(request.getName());\n        \n        plantRepository.save(plant);\n        \n        plant.setNickname(request.getNickname());\n        \n        plantRepository.save(plant);\n        \n        return plant;\n    }\n}\n\ninterface PlantRepository extends JpaRepository<Plant, Long> {\n}\n\n@Entity\nclass Plant {\n    @Id\n    @GeneratedValue(strategy = GenerationType.IDENTITY)\n    private Long id;\n    \n    private String name;\n    private String nickname;\n    \n    public Long getId() { return id; }\n    public String getName() { return name; }\n    public void setName(String name) { this.name = name; }\n    public String getNickname() { return nickname; }\n    public void setNickname(String nickname) { this.nickname = nickname; }\n}\n\nclass PlantRequest {\n    private String name;\n    private String nickname;\n    \n    public String getName() { return name; }\n    public String getNickname() { return nickname; }\n}\n```	1	java	779088941765442387	1
779089119306135556	2025-11-19 21:02:00.81886	2025-11-19 21:02:00.81886	package com.example.laundry;\n\nimport org.springframework.boot.SpringApplication;\nimport org.springframework.boot.autoconfigure.SpringBootApplication;\nimport org.springframework.scheduling.annotation.*;\nimport org.springframework.stereotype.*;\nimport org.springframework.web.bind.annotation.*;\nimport org.springframework.data.jpa.repository.*;\nimport javax.persistence.*;\nimport javax.transaction.Transactional;\nimport java.util.Optional;\n\n@SpringBootApplication\n@EnableAsync\npublic class LaundryApplication {\n    public static void main(String[] args) {\n        SpringApplication.run(LaundryApplication.class, args);\n    }\n}\n\n@Entity\nclass LaundryOrder {\n    @Id\n    @GeneratedValue(strategy = GenerationType.IDENTITY)\n    private Long id;\n\n    private String customerName;\n    private String status; // WAITING, IN_PROGRESS, COMPLETED\n\n    public Long getId() { return id; }\n    public String getCustomerName() { return customerName; }\n    public void setCustomerName(String customerName) { this.customerName = customerName; }\n    public String getStatus() { return status; }\n    public void setStatus(String status) { this.status = status; }\n}\n\ninterface LaundryRepository extends JpaRepository<LaundryOrder, Long> {}\n\n@RestController\n@RequestMapping("/api/laundry")\nclass LaundryController {\n\n    private final LaundryService laundryService;\n\n    public LaundryController(LaundryService laundryService) {\n        this.laundryService = laundryService;\n    }\n\n    @PostMapping("/{id}/process")\n    public String processLaundry(@PathVariable Long id) {\n        laundryService.processLaundry(id);\n        return "Laundry processing started";\n    }\n}\n\n@Service\nclass LaundryService {\n\n    private final LaundryRepository laundryRepository;\n    private final NotificationService notificationService;\n\n    public LaundryService(LaundryRepository laundryRepository, NotificationService notificationService) {\n        this.laundryRepository = laundryRepository;\n        this.notificationService = notificationService;\n    }\n\n    @Transactional\n    public void processLaundry(Long id) {\n        LaundryOrder order = laundryRepository.findById(id)\n                .orElseThrow(() -> new IllegalArgumentException("No order found"));\n\n        order.setStatus("IN_PROGRESS");\n        laundryRepository.save(order);\n\n        // 세탁 완료 후 비동기로 알림 발송\n        notificationService.sendCompletionNotification(order);\n    }\n}\n\n@Service\nclass NotificationService {\n\n    private final LaundryRepository laundryRepository;\n\n    public NotificationService(LaundryRepository laundryRepository) {\n        this.laundryRepository = laundryRepository;\n    }\n\n    @Async\n    @Transactional\n    public void sendCompletionNotification(LaundryOrder order) {\n        order.setStatus("COMPLETED");\n        laundryRepository.save(order);\n        System.out.println("Notification sent to " + order.getCustomerName());\n    }\n}	0	java	779089119239028021	1
779089273752991335	2025-11-19 21:02:37.641247	2025-11-19 21:02:37.641247	package com.laundry.reservation;\n\nimport org.springframework.stereotype.Service;\nimport org.springframework.web.bind.annotation.*;\nimport java.util.*;\n\n@RestController\n@RequestMapping("/api/reservations")\npublic class ReservationController {\n\n    private final ReservationService reservationService;\n\n    public ReservationController(ReservationService reservationService) {\n        this.reservationService = reservationService;\n    }\n\n    @PostMapping("/book")\n    public List<String> book(@RequestBody ReservationRequest request) {\n        return reservationService.addReservation(request);\n    }\n}\n\n@Service\nclass ReservationService {\n\n    private static final List<String> reservations = new ArrayList<>();\n\n    public List<String> addReservation(ReservationRequest request) {\n        reservations.add(request.getUserName());\n        Collections.sort(reservations);\n        return reservations;\n    }\n}\n\nclass ReservationRequest {\n    private String userName;\n\n    public String getUserName() { return userName; }\n}	0	java	779089273685883561	1
779089375775242382	2025-11-19 21:03:01.965872	2025-11-19 21:03:01.965872	package com.algorithm.wordcount;\n\nimport java.util.*;\n\npublic class WordCounter {\n\n    public static void main(String[] args) {\n        String text = "apple banana apple orange banana apple grape grape banana";\n        System.out.println(findMostFrequentWord(text));\n    }\n\n    public static String findMostFrequentWord(String text) {\n        String[] words = text.split(" ");\n        List<String> wordList = new ArrayList<>();\n\n        for (String word : words) {\n            if (!wordList.contains(word)) {\n                wordList.add(word);\n            } else {\n                // 중복 단어면 한 번 더 추가 (등장 횟수만큼)\n                wordList.add(word);\n            }\n        }\n\n        int maxCount = 0;\n        String mostFrequent = null;\n\n        for (String word : wordList) {\n            int count = Collections.frequency(wordList, word);\n            if (count > maxCount) {\n                maxCount = count;\n                mostFrequent = word;\n            }\n        }\n\n        return mostFrequent;\n    }\n}	0	java	779089375687161320	1
779089470335827516	2025-11-19 21:03:24.510834	2025-11-19 21:03:24.510834	package com.office.printer;\n\nimport java.util.*;\nimport java.util.concurrent.*;\n\npublic class PrinterManager {\n\n    private Stack<PrintJob> jobStack = new Stack<>();\n\n    public void submitJob(PrintJob job) {\n        jobStack.push(job);\n    }\n\n    public List<PrintJob> processAll() {\n        List<PrintJob> printed = new ArrayList<>();\n        while (!jobStack.isEmpty()) {\n            printed.add(jobStack.pop());\n            try { Thread.sleep(10); } catch (InterruptedException e) {}\n        }\n        return printed;\n    }\n\n    public void simulateConcurrentSubmission(List<PrintJob> jobs) {\n        ExecutorService executor = Executors.newFixedThreadPool(3);\n        for (PrintJob job : jobs) {\n            executor.submit(() -> submitJob(job));\n        }\n        executor.shutdown();\n        try { executor.awaitTermination(1, TimeUnit.SECONDS); } catch (InterruptedException e) {}\n    }\n}\n\nclass PrintJob {\n    private String docName;\n    private int pages;\n\n    public PrintJob(String docName, int pages) {\n        this.docName = docName;\n        this.pages = pages;\n    }\n\n    public String getDocName() { return docName; }\n    public int getPages() { return pages; }\n}	0	java	779089470285494501	1
779089595573548529	2025-11-19 21:03:54.37003	2025-11-19 21:03:54.37003	package com.member.management;\n\nimport java.util.*;\n\npublic class MemberService {\n\n    private HashSet<Member> members = new HashSet<>();\n\n    public void addMember(String id, String name) {\n        members.add(new Member(new String(id), name));\n    }\n\n    public List<Member> getSortedMembers() {\n        List<Member> list = new ArrayList<>(members);\n        list.sort(Comparator.comparing(Member::getId));\n        return list;\n    }\n\n    public void simulateConcurrentAdd(List<Member> newMembers) {\n        ExecutorService executor = Executors.newFixedThreadPool(3);\n        for (Member m : newMembers) {\n            executor.submit(() -> addMember(m.getId(), m.getName()));\n        }\n        executor.shutdown();\n        try { executor.awaitTermination(1, TimeUnit.SECONDS); } catch (InterruptedException e) {}\n    }\n}\n\nclass Member {\n    private String id;\n    private String name;\n\n    public Member(String id, String name) {\n        this.id = id; this.name = name;\n    }\n\n    public String getId() { return id; }\n    public String getName() { return name; }\n}	0	java	779089595477080360	1
779160304847023054	2025-11-20 01:44:52.774308	2025-11-20 01:44:52.774308	package com.laundry.reservation;\r\n\r\nimport org.springframework.stereotype.Service;\r\nimport org.springframework.web.bind.annotation.*;\r\nimport java.util.*;\r\n\r\n@RestController\r\n@RequestMapping("/api/reservations")\r\npublic class ReservationController {\r\n\r\n    private final ReservationService reservationService;\r\n\r\n    public ReservationController(ReservationService reservationService) {\r\n        this.reservationService = reservationService;\r\n    }\r\n\r\n    @PostMapping("/book")\r\n    public List<String> book(@RequestBody ReservationRequest request) {\r\n        return reservationService.addReservation(request);\r\n    }\r\n}\r\n\r\n@Service\r\nclass ReservationService {\r\n\r\n    private static final List<String> reservations = new ArrayList<>();\r\n\r\n    public List<String> addReservation(ReservationRequest request) {\r\n        reservations.add(request.getUserName());\r\n        Collections.sort(reservations);\r\n        return reservations;\r\n    }\r\n}\r\n\r\nclass ReservationRequest {\r\n    private String userName;\r\n\r\n    public String getUserName() { return userName; }\r\n}\r\n	1	java	779160304444369081	1
\.


--
-- TOC entry 3527 (class 0 OID 16432)
-- Dependencies: 222
-- Data for Name: debugging_problem_code; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.debugging_problem_code (id, created_at, updated_at, content, file_path, language, problem_id, project_type, version) FROM stdin;
779082081066892079	2025-11-19 20:34:02.772753	2025-11-19 20:34:02.772753	import java.util.Scanner;\r\n\r\npublic class Main {\r\n\r\n    public static int multiply(int a, int b) {\r\n        return 0;\r\n    }\r\n\r\n    public static void main(String[] args) {\r\n        Scanner sc = new Scanner(System.in);\r\n        int x = sc.nextInt();\r\n        int y = sc.nextInt();\r\n\r\n        int result = multiply(x, y);\r\n        System.out.println(result);\r\n    }\r\n}	Main.java	java	779082081050114421	PROBLEM	1
779082081087862599	2025-11-19 20:34:02.776771	2025-11-19 20:34:02.776771	import java.util.Scanner;\r\n\r\npublic class Main {\r\n\r\n    public static int multiply(int a, int b) {\r\n        return a * b;\r\n    }\r\n\r\n    public static void main(String[] args) {\r\n        Scanner sc = new Scanner(System.in);\r\n        int x = sc.nextInt();\r\n        int y = sc.nextInt();\r\n\r\n        int result = multiply(x, y);\r\n        System.out.println(result);\r\n    }\r\n}	Main.java	java	779082081050114421	SOLUTION	1
779083956382151803	2025-11-19 20:41:29.881505	2025-11-19 20:41:29.881505	import java.util.Scanner;\r\n\r\npublic class Main {\r\n\r\n    public static int multiply(int a, int b) {\r\n        return 0;\r\n    }\r\n\r\n    public static void main(String[] args) {\r\n        Scanner sc = new Scanner(System.in);\r\n        int x = sc.nextInt();\r\n        int y = sc.nextInt();\r\n\r\n        int result = multiply(x, y);\r\n        System.out.println(result);\r\n    }\r\n}	Main.java	java	779083956373762956	PROBLEM	1
779083956382151804	2025-11-19 20:41:29.881823	2025-11-19 20:41:29.881823	import java.util.Scanner;\r\n\r\npublic class Main {\r\n\r\n    public static int multiply(int a, int b) {\r\n        return a * b;\r\n    }\r\n\r\n    public static void main(String[] args) {\r\n        Scanner sc = new Scanner(System.in);\r\n        int x = sc.nextInt();\r\n        int y = sc.nextInt();\r\n\r\n        int result = multiply(x, y);\r\n        System.out.println(result);\r\n    }\r\n}	Main.java	java	779083956373762956	SOLUTION	1
\.


--
-- TOC entry 3528 (class 0 OID 16447)
-- Dependencies: 223
-- Data for Name: debugging_test_cases; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.debugging_test_cases (id, created_at, is_hidden, memory_limit_mb, problem_id, timeout_ms, updated_at, version, input_data, output_data, test_case_number) FROM stdin;
779082081096252079	2025-11-19 20:34:02.77945	f	256	779082081050114421	5000	2025-11-19 20:34:02.77945	1	1 3 	3	1
779082081113028328	2025-11-19 20:34:02.782914	f	256	779082081050114421	5000	2025-11-19 20:34:02.782914	1	2 5 	10	2
779082081117222651	2025-11-19 20:34:02.783232	f	256	779082081050114421	5000	2025-11-19 20:34:02.783232	1	3 7	21	3
779083956386346053	2025-11-19 20:41:29.882258	f	256	779083956373762956	5000	2025-11-19 20:41:29.882258	1	1 1	2	1
779083956386346054	2025-11-19 20:41:29.882518	f	256	779083956373762956	5000	2025-11-19 20:41:29.882518	1	2 2	4	2
779083956386346055	2025-11-19 20:41:29.882742	f	256	779083956373762956	5000	2025-11-19 20:41:29.882742	1	10 10	100	3
\.


--
-- TOC entry 3529 (class 0 OID 16464)
-- Dependencies: 224
-- Data for Name: intent_problem_code; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.intent_problem_code (id, created_at, updated_at, content, language, problem_id, version) FROM stdin;
779084795633023353	2025-11-19 20:44:49.975619	2025-11-19 20:44:49.975619	public class Main{\r\n\tpublic static void main(String[] args){\r\n\t\t\tSystem.out.println("Hello,");\r\n\t\t\tSystem.out.println("World!!");\r\n\t}\r\n}	java	779084795628830675	1
\.


--
-- TOC entry 3530 (class 0 OID 16478)
-- Dependencies: 225
-- Data for Name: intent_question_answers; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.intent_question_answers (id, created_at, updated_at, answer, end_line, problem_id, question, question_number, start_line, version) FROM stdin;
779084795653992486	2025-11-19 20:44:49.980348	2025-11-19 20:44:49.980348	작성자는 'Hello, World!!'를 한 줄로 출력하려고 했지만, System.out.println() 메서드는 출력 후 줄바꿈을 수행하기 때문에 두 줄로 출력됩니다. 한 줄로 출력하려면 print() 메서드를 사용하거나, 두 문자열을 하나로 합쳐 한 번에 출력하면 됩니다.	5	779084795628830675	현재 코드가 두 줄로 출력되는 이유는 무엇이며 해결 방안을 제시하세요.	1	3	1
\.


--
-- TOC entry 3531 (class 0 OID 16495)
-- Dependencies: 226
-- Data for Name: problem_base; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.problem_base (problem_id, created_at, updated_at, author_user_email, author_user_id, author_user_name, problem_mode, problem_no, problem_type) FROM stdin;
779081299181516582	2025-11-19 20:30:56.375087	2025-11-19 20:30:56.375087	kwonsh4396@gmail.com	778249806652711900	kwonsh4396@gmail.com	PRACTICE	1065	ASSIGNMENT
779082081050114421	2025-11-19 20:34:02.767865	2025-11-19 20:34:02.767865	ar61208@gmail.com	778591842480235210	ar61208@gmail.com	PRACTICE	1066	DEBUGGING
779083615519455850	2025-11-19 20:40:08.61363	2025-11-19 20:40:08.61363	ar61208@gmail.com	778591842480235210	ar61208@gmail.com	PRACTICE	1067	ASSIGNMENT
779083956373762956	2025-11-19 20:41:29.879537	2025-11-19 20:41:29.879537	kwonsh4396@gmail.com	778249806652711900	kwonsh4396@gmail.com	PRACTICE	1068	DEBUGGING
779084795628830675	2025-11-19 20:44:49.973226	2025-11-19 20:44:49.973226	ar61208@gmail.com	778591842480235210	ar61208@gmail.com	PRACTICE	1069	INTENT
779086441570187349	2025-11-19 20:51:22.397087	2025-11-19 20:51:22.397087	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1070	CODE_REVIEW
779086702783050407	2025-11-19 20:52:24.674993	2025-11-19 20:52:24.674993	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1071	CODE_REVIEW
779086857544481700	2025-11-19 20:53:01.572876	2025-11-19 20:53:01.572876	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1072	CODE_REVIEW
779086967749819402	2025-11-19 20:53:27.847885	2025-11-19 20:53:27.847885	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1073	CODE_REVIEW
779087057839275933	2025-11-19 20:53:49.326404	2025-11-19 20:53:49.326404	ar61208@gmail.com	778591842480235210	ar61208@gmail.com	PRACTICE	1074	CODE_REVIEW
779087217927470377	2025-11-19 20:54:27.494571	2025-11-19 20:54:27.494571	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1075	CODE_REVIEW
779087295639533936	2025-11-19 20:54:46.022336	2025-11-19 20:54:46.022336	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1076	CODE_REVIEW
779087530197595616	2025-11-19 20:55:41.945337	2025-11-19 20:55:41.945337	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1077	CODE_REVIEW
779088138136793801	2025-11-19 20:58:06.889896	2025-11-19 20:58:06.889896	ar61208@gmail.com	777833999303807752	ar61208@gmail.com	PRACTICE	1078	CODE_REVIEW
779088381268013232	2025-11-19 20:59:04.856286	2025-11-19 20:59:04.856286	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1079	CODE_REVIEW
779088941765442387	2025-11-19 21:01:18.489397	2025-11-19 21:01:18.489397	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1080	CODE_REVIEW
779089119239028021	2025-11-19 21:02:00.803014	2025-11-19 21:02:00.803014	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1081	CODE_REVIEW
779089273685883561	2025-11-19 21:02:37.626171	2025-11-19 21:02:37.626171	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1082	CODE_REVIEW
779089375687161320	2025-11-19 21:03:01.944594	2025-11-19 21:03:01.944594	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1083	CODE_REVIEW
779089470285494501	2025-11-19 21:03:24.498876	2025-11-19 21:03:24.498876	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1084	CODE_REVIEW
779089595477080360	2025-11-19 21:03:54.346581	2025-11-19 21:03:54.346581	ujs9901@gmail.com	778056917367992497	ujs9901@gmail.com	PRACTICE	1085	CODE_REVIEW
779160304444369081	2025-11-20 01:44:52.696269	2025-11-20 01:44:52.696269	teamdumvad203@gmail.com	778463999024769236	teamdumvad203@gmail.com	PRACTICE	1086	CODE_REVIEW
\.


--
-- TOC entry 3533 (class 0 OID 16512)
-- Dependencies: 228
-- Data for Name: problem_tags; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.problem_tags (id, created_at, updated_at, problem_id, tag_id) FROM stdin;
1	2025-11-19 20:51:22.438541	2025-11-19 20:51:22.438541	779086441570187349	1
2	2025-11-19 20:51:22.449983	2025-11-19 20:51:22.449983	779086441570187349	2
3	2025-11-19 20:51:22.456965	2025-11-19 20:51:22.456965	779086441570187349	3
4	2025-11-19 20:51:22.462813	2025-11-19 20:51:22.462813	779086441570187349	4
5	2025-11-19 20:52:24.691985	2025-11-19 20:52:24.691985	779086702783050407	5
6	2025-11-19 20:52:24.703318	2025-11-19 20:52:24.703318	779086702783050407	6
7	2025-11-19 20:53:01.581076	2025-11-19 20:53:01.581076	779086857544481700	7
8	2025-11-19 20:53:01.586146	2025-11-19 20:53:01.586146	779086857544481700	8
9	2025-11-19 20:53:27.856448	2025-11-19 20:53:27.856448	779086967749819402	9
10	2025-11-19 20:53:27.861119	2025-11-19 20:53:27.861119	779086967749819402	10
11	2025-11-19 20:53:27.866037	2025-11-19 20:53:27.866037	779086967749819402	11
12	2025-11-19 20:53:27.872193	2025-11-19 20:53:27.872193	779086967749819402	12
13	2025-11-19 20:54:27.50131	2025-11-19 20:54:27.50131	779087217927470377	7
14	2025-11-19 20:54:27.510282	2025-11-19 20:54:27.510282	779087217927470377	13
15	2025-11-19 20:54:27.514965	2025-11-19 20:54:27.514965	779087217927470377	14
16	2025-11-19 20:54:27.519605	2025-11-19 20:54:27.519605	779087217927470377	15
17	2025-11-19 20:54:27.524079	2025-11-19 20:54:27.524079	779087217927470377	16
18	2025-11-19 20:54:46.026167	2025-11-19 20:54:46.026167	779087295639533936	7
19	2025-11-19 20:54:46.037528	2025-11-19 20:54:46.037528	779087295639533936	17
20	2025-11-19 20:54:46.04266	2025-11-19 20:54:46.04266	779087295639533936	18
21	2025-11-19 20:54:46.046943	2025-11-19 20:54:46.046943	779087295639533936	19
22	2025-11-19 20:54:46.051563	2025-11-19 20:54:46.051563	779087295639533936	20
23	2025-11-19 20:55:41.950044	2025-11-19 20:55:41.950044	779087530197595616	9
24	2025-11-19 20:55:41.96477	2025-11-19 20:55:41.96477	779087530197595616	21
25	2025-11-19 20:55:41.970814	2025-11-19 20:55:41.970814	779087530197595616	22
26	2025-11-19 20:55:41.976216	2025-11-19 20:55:41.976216	779087530197595616	23
27	2025-11-19 20:59:04.860727	2025-11-19 20:59:04.860727	779088381268013232	7
28	2025-11-19 20:59:04.866586	2025-11-19 20:59:04.866586	779088381268013232	24
29	2025-11-19 20:59:04.870874	2025-11-19 20:59:04.870874	779088381268013232	25
30	2025-11-19 20:59:04.875071	2025-11-19 20:59:04.875071	779088381268013232	26
31	2025-11-19 21:01:18.498571	2025-11-19 21:01:18.498571	779088941765442387	27
32	2025-11-19 21:01:18.502852	2025-11-19 21:01:18.502852	779088941765442387	28
33	2025-11-19 21:01:18.509934	2025-11-19 21:01:18.509934	779088941765442387	29
34	2025-11-19 21:02:00.806891	2025-11-19 21:02:00.806891	779089119239028021	27
35	2025-11-19 21:02:00.813605	2025-11-19 21:02:00.813605	779089119239028021	30
36	2025-11-19 21:02:00.817794	2025-11-19 21:02:00.817794	779089119239028021	31
37	2025-11-19 21:02:37.633467	2025-11-19 21:02:37.633467	779089273685883561	32
38	2025-11-19 21:02:37.640178	2025-11-19 21:02:37.640178	779089273685883561	33
39	2025-11-19 21:03:01.949938	2025-11-19 21:03:01.949938	779089375687161320	33
40	2025-11-19 21:03:01.961476	2025-11-19 21:03:01.961476	779089375687161320	34
41	2025-11-19 21:03:24.50739	2025-11-19 21:03:24.50739	779089470285494501	33
42	2025-11-19 21:03:54.35885	2025-11-19 21:03:54.35885	779089595477080360	33
43	2025-11-20 01:44:52.734434	2025-11-20 01:44:52.734434	779160304444369081	32
\.


--
-- TOC entry 3534 (class 0 OID 16522)
-- Dependencies: 229
-- Data for Name: problems; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.problems (id, created_at, updated_at, description, is_current_version, problem_id, status, title, version) FROM stdin;
779081299424784419	2025-11-19 20:30:56.414689	2025-11-19 20:30:56.414689	더하기, 빼기, 곱하기, 나누기를 완성하세요	t	779081299181516582	APPROVED	계산기 계산하기	1
779082081054306820	2025-11-19 20:34:02.768596	2025-11-19 20:34:02.768596	주어진 코드는 두 정수 `a`, `b`를 입력받아\n`multiply(a, b)` 메서드를 호출해 그 결과를 출력하는 구조입니다.\n\n그러나 `multiply` 메서드는 현재 **항상 0을 반환**하도록 되어 있어\n의도한 기능을 수행하지 못합니다.\n\n즉, 이 문제는 **`multiply` 메서드를 올바르게 구현해**\n**두 숫자의 곱을 계산하는 기능을 완성하는 것**이 목적입니다.	t	779082081050114421	APPROVED	0에서 벗어나기	1
779083615523649678	2025-11-19 20:40:08.614248	2025-11-19 20:40:08.614248	한때 완벽하게 작동하던 계산기가 있었다.\n숫자를 넣으면 답이 나오고,\n연산자를 누르면 값이 흘러가는…\n그야말로 **수학의 심장**이었다.\n\n\n\n하지만 어느 날, 계산기는 침묵했다.\n버튼을 눌러도, 식을 입력해도—\n**아무런 계산도 하지 못한 채 0만 내뱉는 빈 껍데기**가 되어버렸다.\n\n\n\n개발자들은 하나둘 포기했고,\n마지막으로 이 고장 난 계산기를 맡게 된 사람은 바로 **당신**.\n\n코드를 열어보니, 모든 문제의 근원인 `calculate` 함수는 비어 있었다.\n마치 누군가가 “여길 네 손으로 완성하라”고 남겨둔 듯.\n\n\n\n이 문제에서 당신의 임무는 하나다.\n\n\n\n**사칙연산의 숨을 불어넣고, 멈춰버린 계산기의 심장을 다시 뛰게 만드는 것.**	t	779083615519455850	APPROVED	멈춰버린 계산기의 심장을 다시 뛰게 하라	1
779083956377960138	2025-11-19 20:41:29.880086	2025-11-19 20:41:29.880086	곱하기가 정상적으로 동작하도록 코드를 완성하세요	t	779083956373762956	APPROVED	계산기 만들기	1
779086441574383455	2025-11-19 20:51:22.397703	2025-11-19 20:51:22.397703	이커머스 서비스의 주문 처리 API입니다. 코드를 리뷰하고 문제점을 작성해주세요.	t	779086441570187349	APPROVED	이커머스 서비스 분석하기	1
779086702795633179	2025-11-19 20:52:24.677886	2025-11-19 20:52:24.677886	김싸피는 대학생 대상 출결 관리 시스템을 개발 중입니다.\n학생이 강의실에 입장할 때마다 출석 로그를 DB에 기록하려고 합니다.\n\n`attendance` 테이블은 다음과 같이 정의되어 있습니다.\n\n```sql\nCREATE TABLE attendance (\n    id INT AUTO_INCREMENT PRIMARY KEY,\n    student_id INT NOT NULL,\n    lecture_id INT NOT NULL,\n    check_time DATETIME NOT NULL\n);\n```\n\n학생이 하루에 한 번만 출석 처리되어야 하지만,\n현재는 학생이 강의실을 나갔다 들어올 때마다 같은 날에도 여러 번 출석 기록이 찍히고 있습니다.\n\n아래 코드를 리뷰하고, 문제점을 찾아 수정 방향을 제시하세요.	t	779086702783050407	APPROVED	대학생 출석 시스템	1
779086857548677007	2025-11-19 20:53:01.573425	2025-11-19 20:53:01.573425	김싸피는 천국의 천사 프로필 업데이트 서비스를 개발 중입니다.\n레거시 시스템에서 날개 정보를 받아와 총 날개 수를 계산하고 천사 등급을 결정합니다.\n하지만 일반 천사(Guardian)의 프로필을 업데이트할 때 문제가 발생하고 있습니다.\n코드를 리뷰하고 문제점을 지적해주세요.	t	779086857544481700	APPROVED	천사들의 날개 수 세기	1
779086967754013714	2025-11-19 20:53:27.848663	2025-11-19 20:53:27.848663	김싸피는 음악 스트리밍 서비스의 플레이리스트 생성 기능을 개발 중입니다.\n사용자가 여러 곡을 선택하면 중복된 곡을 제거하고 플레이리스트를 만들어야 합니다.\nHashSet을 사용해 중복 제거를 구현했지만, 같은 곡이 여러 번 추가되는 문제가 발생하고 있습니다.\n코드를 리뷰하고 문제점을 지적해주세요.	t	779086967749819402	APPROVED	플레이리스트 만들기	1
779087217931665309	2025-11-19 20:54:27.495126	2025-11-19 20:54:27.495126	김싸피는 음식 배달 서비스의 주문 처리 시스템을 개발 중입니다.\n주문 처리 로직에 로깅, 성능 측정, 보안 검증을 추가하기 위해 Spring AOP를 적용했습니다.\n하지만 AOP가 예상대로 동작하지 않는 부분들이 있습니다.\n코드를 리뷰하고 문제점을 지적해주세요.	t	779087217927470377	APPROVED	로그 추가하기	1
779087530197595617	2025-11-19 20:55:41.945827	2025-11-19 20:55:41.945827	김싸피는 회원가입 시스템을 개발 중입니다.\n이메일 형식을 검증하고, 외부 이메일 검증 API를 호출하여 실제 사용 가능한 이메일인지 확인합니다.\n하지만 컴파일 에러가 발생하거나, 특정 상황에서 예외가 제대로 처리되지 않는 문제가 있습니다.\n코드를 리뷰하고 문제점을 지적해주세요.	t	779087530197595616	APPROVED	회원가입 예외 처리 오류	1
779084795628830676	2025-11-19 20:44:49.973778	2025-11-19 20:44:49.973778	구미에 사는 박철규는 고성현 컨설턴트님께서 알려준 출력을 해보려고 한다.\n\n한 줄로 출력을 원하였으나 계속 두 줄로 출력이 된다. 김싸피를 도와주자	t	779084795628830675	APPROVED	Hello, World!!	1
779087057839275934	2025-11-19 20:53:49.326898	2025-11-19 20:53:49.326898	김싸피는 “동물 보호소 관리 시스템”을 개발 중입니다.\n\n포획된 동물의 정보를 기록하고, 등록된 동물의 포획 횟수를 관리하는 API를 만들었습니다.\n\n시스템은 여러 보호팀이 동시에 포획 결과를 등록할 수 있도록 설계되어 있습니다.\n\n코드를 검토하고 문제점과 개선 방향을 지적해주세요.	t	779087057839275933	APPROVED	동물 보호소	1
779087295639533937	2025-11-19 20:54:46.022872	2025-11-19 20:54:46.022872	김싸피는 쇼핑몰의 주문 취소 기능을 개발 중입니다.\n주문을 취소하면 사용한 포인트를 환불해야 하는데, 포인트 환불이 실패하면 주문 취소도 롤백되어야 합니다.\n@Transactional을 적절히 달았다고 생각했지만, 포인트 환불이 실패해도 주문이 취소되는 문제가 발생하고 있습니다.\n코드를 리뷰하고 문제점을 지적해주세요.	t	779087295639533936	APPROVED	쇼핑몰 개발	1
779088381268013233	2025-11-19 20:59:04.856743	2025-11-19 20:59:04.856743	CartService에서 Singleton Bean의 상태를 공유해 사용자별 장바구니 데이터가 섞이는 문제와, CartItem DTO에 Setter가 없어 JSON 역직렬화가 실패하는 문제를 검토합니다.	t	779088381268013232	APPROVED	장바구니	1
779088941765442388	2025-11-19 21:01:18.489857	2025-11-19 21:01:18.489857	김싸피는 식물 등록 API를 개발 중입니다. 식물 이름을 먼저 저장하고, 닉네임을 추가로 설정한 뒤 다시 저장하는 로직을 구현했습니다. API 응답으로는 nickname이 정상적으로 표시되지만 id가 null로 나오고, 데이터베이스를 확인하면 첫 번째 레코드의 nickname이 null이며, plant 테이블에 데이터가 2개씩 중복으로 생성됩니다. 코드를 리뷰하고 문제점을 지적해주세요.\n\n[DB 스키마]\nCREATE TABLE plants (\n    id BIGINT PRIMARY KEY AUTO_INCREMENT,\n    name VARCHAR(100) NOT NULL,\n    nickname VARCHAR(100)\n);	t	779088941765442387	APPROVED	식물 이름 짓기	1
779089119243221252	2025-11-19 21:02:00.803584	2025-11-19 21:02:00.803584	김싸피는 세탁소 관리 애플리케이션을 개발하고 있습니다. 이 시스템은 고객이 맡긴 세탁물을 등록하고, 세탁이 완료되면 고객에게 알림을 보내는 기능을 제공합니다. 성능을 높이기 위해 김싸피는 세탁 완료 후 알림 전송 로직을 비동기(@Async) 로 처리했습니다. 또한 세탁 상태를 `IN_PROGRESS` → `COMPLETED` 로 변경하는 로직을 서비스 레이어에서 관리하고 있습니다.	t	779089119239028021	APPROVED	빨래	1
779089273690077366	2025-11-19 21:02:37.626676	2025-11-19 21:02:37.626676	‘빨래방 예약 관리 시스템’을 개발 중인 김싸피는,고객들이 세탁기 사용을 예약하면 이를 List로 관리하고, 마지막에 정렬 후 순서대로 처리하는 기능을 구현했습니다.	t	779089273685883561	APPROVED	뒤죽박죽 세탁물	1
779089375691356268	2025-11-19 21:03:01.945089	2025-11-19 21:03:01.945089	김싸피는 주어진 문장에서 가장 많이 등장한 단어를 찾는 프로그램을 작성하고 있습니다. 문장을 공백 기준으로 나눈 뒤, 각 단어의 등장 횟수를 세어 최빈값을 출력하는 기능을 구현했습니다.\n\n테스트 케이스에서는 정상적으로 작동하지만, 입력 문장이 길어질수록 실행 속도가 급격히 느려지고 결과가 이상하게 출력되는 문제가 발생하고 있습니다.	t	779089375687161320	APPROVED	가장 많이 등장한 단어	1
779089470289689698	2025-11-19 21:03:24.499354	2025-11-19 21:03:24.499354	김싸피는 사무실 프린터 관리 시스템을 개발 중입니다. 여러 사용자가 동시에 프린터에 문서를 등록하고, 순서대로 출력해야 하지만, 테스트 환경에서는 문서가 뒤죽박죽 출력되거나 일부 문서가 누락되는 문제가 발생했습니다.	t	779089470285494501	APPROVED	사무실 프린터	1
779089595481274420	2025-11-19 21:03:54.347113	2025-11-19 21:03:54.347113	김싸피는 회원 관리 프로그램을 만들고 있습니다. 회원 ID를 저장하여 중복 등록을 막으려 했지만, 테스트 중 동일한 회원이 여러 번 저장되는 현상이 발생했습니다.	t	779089595477080360	APPROVED	중복 회원	1
779088138140987624	2025-11-19 20:58:06.890472	2025-11-19 20:58:06.890472	김싸피는 정원 관리 애플리케이션을 개발하고 있습니다.\n\n이 애플리케이션은 식물의 생장 기록을 저장하고, 일정 주기마다 자동으로 물을 주는 기능을 제공합니다.\n\n이를 위해 김싸피는 다음 두 개의 서비스 클래스를 만들었습니다.\n\n* `- GrowthService`: 식물의 성장 데이터를 기록\n* `- WateringService`: 물 주기 관련 정보를 관리\n\n코드를 리뷰하고 문제점을 지적해주세요.	t	779088138136793801	APPROVED	자라나라 식물식물	1
779160304607944763	2025-11-20 01:44:52.717282	2025-11-20 01:44:52.717282	빨래방 예약 관리 시스템을 개발 중인 김싸피는,\n\n고객들이 세탁기 사용을 예약하면 이를 List로 관리하고,\n\n마지막에 정렬 후 순서대로 처리하는 기능을 구현했습니다.\n\n코드를 리뷰하고 개선점을 말해주세요.	t	779160304444369081	APPROVED	뒤죽박죽 세탁물	1
\.


--
-- TOC entry 3536 (class 0 OID 16539)
-- Dependencies: 231
-- Data for Name: tags; Type: TABLE DATA; Schema: public; Owner: dumva
--

COPY public.tags (id, created_at, updated_at, tag_name) FROM stdin;
1	2025-11-19 20:51:22.404029	2025-11-19 20:51:22.404029	security
2	2025-11-19 20:51:22.447981	2025-11-19 20:51:22.447981	jdbc
3	2025-11-19 20:51:22.45489	2025-11-19 20:51:22.45489	concurrency
4	2025-11-19 20:51:22.461251	2025-11-19 20:51:22.461251	best-practices
5	2025-11-19 20:52:24.685171	2025-11-19 20:52:24.685171	database
6	2025-11-19 20:52:24.701692	2025-11-19 20:52:24.701692	sql
7	2025-11-19 20:53:01.576812	2025-11-19 20:53:01.576812	spring
8	2025-11-19 20:53:01.584745	2025-11-19 20:53:01.584745	nullpointerexception
9	2025-11-19 20:53:27.852803	2025-11-19 20:53:27.852803	java
10	2025-11-19 20:53:27.859696	2025-11-19 20:53:27.859696	hashset
11	2025-11-19 20:53:27.864602	2025-11-19 20:53:27.864602	equals_hashcode
12	2025-11-19 20:53:27.870715	2025-11-19 20:53:27.870715	collection
13	2025-11-19 20:54:27.508771	2025-11-19 20:54:27.508771	aop
14	2025-11-19 20:54:27.513521	2025-11-19 20:54:27.513521	proxy
15	2025-11-19 20:54:27.518306	2025-11-19 20:54:27.518306	aspect
16	2025-11-19 20:54:27.522781	2025-11-19 20:54:27.522781	self_invocation
17	2025-11-19 20:54:46.033329	2025-11-19 20:54:46.033329	transaction
18	2025-11-19 20:54:46.041346	2025-11-19 20:54:46.041346	transactional
19	2025-11-19 20:54:46.045636	2025-11-19 20:54:46.045636	rollback
20	2025-11-19 20:54:46.050273	2025-11-19 20:54:46.050273	예외_처리
21	2025-11-19 20:55:41.96244	2025-11-19 20:55:41.96244	exception
22	2025-11-19 20:55:41.969228	2025-11-19 20:55:41.969228	checked_exception
23	2025-11-19 20:55:41.974683	2025-11-19 20:55:41.974683	runtime_exception
24	2025-11-19 20:59:04.86541	2025-11-19 20:59:04.86541	singleton
25	2025-11-19 20:59:04.869334	2025-11-19 20:59:04.869334	dto
26	2025-11-19 20:59:04.873802	2025-11-19 20:59:04.873802	jackson
27	2025-11-19 21:01:18.493027	2025-11-19 21:01:18.493027	jpa
28	2025-11-19 21:01:18.501543	2025-11-19 21:01:18.501543	spring data jpa
29	2025-11-19 21:01:18.505833	2025-11-19 21:01:18.505833	영속성
30	2025-11-19 21:02:00.812265	2025-11-19 21:02:00.812265	비동기
31	2025-11-19 21:02:00.816508	2025-11-19 21:02:00.816508	쓰레드
32	2025-11-19 21:02:37.629755	2025-11-19 21:02:37.629755	동시성
33	2025-11-19 21:02:37.638889	2025-11-19 21:02:37.638889	자료구조
34	2025-11-19 21:03:01.959785	2025-11-19 21:03:01.959785	알고리즘
\.


--
-- TOC entry 3542 (class 0 OID 0)
-- Dependencies: 227
-- Name: problem_tags_id_seq; Type: SEQUENCE SET; Schema: public; Owner: dumva
--

SELECT pg_catalog.setval('public.problem_tags_id_seq', 43, true);


--
-- TOC entry 3543 (class 0 OID 0)
-- Dependencies: 230
-- Name: tags_id_seq; Type: SEQUENCE SET; Schema: public; Owner: dumva
--

SELECT pg_catalog.setval('public.tags_id_seq', 34, true);


--
-- TOC entry 3334 (class 2606 OID 16399)
-- Name: assignment_problem_code assignment_problem_code_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.assignment_problem_code
    ADD CONSTRAINT assignment_problem_code_pkey PRIMARY KEY (id);


--
-- TOC entry 3338 (class 2606 OID 16416)
-- Name: code_review_answers code_review_answers_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.code_review_answers
    ADD CONSTRAINT code_review_answers_pkey PRIMARY KEY (id);


--
-- TOC entry 3342 (class 2606 OID 16431)
-- Name: code_review_problem code_review_problem_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.code_review_problem
    ADD CONSTRAINT code_review_problem_pkey PRIMARY KEY (id);


--
-- TOC entry 3346 (class 2606 OID 16446)
-- Name: debugging_problem_code debugging_problem_code_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.debugging_problem_code
    ADD CONSTRAINT debugging_problem_code_pkey PRIMARY KEY (id);


--
-- TOC entry 3350 (class 2606 OID 16463)
-- Name: debugging_test_cases debugging_test_cases_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.debugging_test_cases
    ADD CONSTRAINT debugging_test_cases_pkey PRIMARY KEY (id);


--
-- TOC entry 3354 (class 2606 OID 16477)
-- Name: intent_problem_code intent_problem_code_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.intent_problem_code
    ADD CONSTRAINT intent_problem_code_pkey PRIMARY KEY (id);


--
-- TOC entry 3358 (class 2606 OID 16494)
-- Name: intent_question_answers intent_question_answers_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.intent_question_answers
    ADD CONSTRAINT intent_question_answers_pkey PRIMARY KEY (id);


--
-- TOC entry 3362 (class 2606 OID 16510)
-- Name: problem_base problem_base_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.problem_base
    ADD CONSTRAINT problem_base_pkey PRIMARY KEY (problem_id);


--
-- TOC entry 3366 (class 2606 OID 16521)
-- Name: problem_tags problem_tags_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.problem_tags
    ADD CONSTRAINT problem_tags_pkey PRIMARY KEY (id);


--
-- TOC entry 3370 (class 2606 OID 16537)
-- Name: problems problems_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.problems
    ADD CONSTRAINT problems_pkey PRIMARY KEY (id);


--
-- TOC entry 3374 (class 2606 OID 16547)
-- Name: tags tags_pkey; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.tags
    ADD CONSTRAINT tags_pkey PRIMARY KEY (id);


--
-- TOC entry 3340 (class 2606 OID 16551)
-- Name: code_review_answers uk1tw997pdqrjbq9g6vk0snlg4; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.code_review_answers
    ADD CONSTRAINT uk1tw997pdqrjbq9g6vk0snlg4 UNIQUE (problem_id, answer_number, version);


--
-- TOC entry 3376 (class 2606 OID 16569)
-- Name: tags uk2c6s9hekidseaj5vbgb3pgy3k; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.tags
    ADD CONSTRAINT uk2c6s9hekidseaj5vbgb3pgy3k UNIQUE (tag_name);


--
-- TOC entry 3372 (class 2606 OID 16567)
-- Name: problems uk84nrgo9cyundawxx4ov65e7bn; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.problems
    ADD CONSTRAINT uk84nrgo9cyundawxx4ov65e7bn UNIQUE (problem_id, version);


--
-- TOC entry 3348 (class 2606 OID 16555)
-- Name: debugging_problem_code uk_debugging_problem_file; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.debugging_problem_code
    ADD CONSTRAINT uk_debugging_problem_file UNIQUE (problem_id, version, project_type, file_path);


--
-- TOC entry 3352 (class 2606 OID 16557)
-- Name: debugging_test_cases uk_debugging_test_case; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.debugging_test_cases
    ADD CONSTRAINT uk_debugging_test_case UNIQUE (problem_id, version, test_case_number);


--
-- TOC entry 3336 (class 2606 OID 16549)
-- Name: assignment_problem_code uk_file_path; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.assignment_problem_code
    ADD CONSTRAINT uk_file_path UNIQUE (problem_id, version, project_type, file_path);


--
-- TOC entry 3356 (class 2606 OID 16559)
-- Name: intent_problem_code ukeyv0npx8qte751tg0olyyv3yd; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.intent_problem_code
    ADD CONSTRAINT ukeyv0npx8qte751tg0olyyv3yd UNIQUE (problem_id, version);


--
-- TOC entry 3360 (class 2606 OID 16561)
-- Name: intent_question_answers ukgics84k4x04fu0lqqwpgwpufb; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.intent_question_answers
    ADD CONSTRAINT ukgics84k4x04fu0lqqwpgwpufb UNIQUE (problem_id, question_number, version);


--
-- TOC entry 3368 (class 2606 OID 16565)
-- Name: problem_tags ukpj4i4umbapr8nn6q0fevvw3av; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.problem_tags
    ADD CONSTRAINT ukpj4i4umbapr8nn6q0fevvw3av UNIQUE (problem_id, tag_id);


--
-- TOC entry 3364 (class 2606 OID 16563)
-- Name: problem_base ukqsxgwala58m5s6qkrlkrjpyi1; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.problem_base
    ADD CONSTRAINT ukqsxgwala58m5s6qkrlkrjpyi1 UNIQUE (problem_no);


--
-- TOC entry 3344 (class 2606 OID 16553)
-- Name: code_review_problem uksc5mx3m2pdy4pnlp22kkm6fjp; Type: CONSTRAINT; Schema: public; Owner: dumva
--

ALTER TABLE ONLY public.code_review_problem
    ADD CONSTRAINT uksc5mx3m2pdy4pnlp22kkm6fjp UNIQUE (problem_id, version);


-- Completed on 2025-11-25 10:01:50

--
-- PostgreSQL database dump complete
--

\unrestrict fUeJbO0TiTlnKYh2hOxcHAwafQDONlvWxG8evocfjWhsr4TSCvR0UopZPiwutbO


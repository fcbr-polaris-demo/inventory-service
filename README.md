# java-inventory

Small inventory service written in plain Java 17, used as the Java example of the AppSec suite.

The code has intentional security flaws (SQL injection, OS command injection, path traversal, XXE, insecure deserialization, reflected XSS, weak hashing, predictable tokens and hardcoded secrets) and uses outdated open source components with known vulnerabilities (log4j 2.14.1, jackson-databind 2.9.8, commons-collections 3.2.1, snakeyaml 1.30, h2 1.4.200).

**Do not deploy this application.**

## Build

```
mvn -B package
```

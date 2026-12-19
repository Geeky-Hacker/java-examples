# spring-binder-autogrow-guard

Shows the collection auto-grow behaviour of Spring's DataBinder with direct field access (CVE-2026-123897) and a small guard that rejects large indexed parameters.
Run it with `mvn verify`. Change `spring.version` to 7.0.11 or later to see the fixed behaviour (the vulnerable-version test is then skipped).

# Related articles

- [Spring CVE December 2026: Spring Framework DoS and what to upgrade](https://www.geekyhacker.com/spring-cve-december-2026-framework-dos-upgrade/)

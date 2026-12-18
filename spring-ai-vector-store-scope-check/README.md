# spring-ai-vector-store-scope-check

A small model of the Spring AI vector store filter issues: a result scope guard for tenant isolation and a numeric comparison that shows the double precision problem above 2^53. It uses no Spring AI, Redis, Oracle or AWS.

Run it with `mvn verify`.

# Related articles

- [Spring AI vector store CVEs: metadata filters that leak](https://www.geekyhacker.com/spring-ai-vector-store-cves-metadata-filters/)

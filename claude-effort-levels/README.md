# Claude effort levels

Calls Claude Opus 5.6 and Sonnet 5.6 with Spring AI and LangChain4j and prints tokens, latency and cost per effort level.
Run `mvn verify` for the offline tests, or set `ANTHROPIC_API_KEY` and run `mvn compile exec:java` (paid API calls, add `-Dexec.args="langchain4j low max"` to choose the client and levels).

# Related articles

- [Claude Opus 5.6 from Java with Spring AI and LangChain4j](https://www.geekyhacker.com/claude-opus-5-6-java-spring-ai-langchain4j/)

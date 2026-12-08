# g1-default-container-check

Shows which garbage collector HotSpot selects under different CPU and memory settings, and reproduces the pre-JDK 27 "server class machine" rule that JEP 523 removes.
Run `mvn verify`, or `java -cp target/classes com.geekyhacker.gc.CollectorReport` with flags such as `-XX:ActiveProcessorCount=1`.

# Related articles

- [JEP 523 in JDK 27: G1 is now the default in small containers](https://www.geekyhacker.com/jep-523-g1-default-small-containers/)

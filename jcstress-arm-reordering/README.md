# jcstress ARM reordering

Shows unsafe publication with jcstress and fixes it with volatile, VarHandle acquire/release and final fields.
Run `mvn clean verify`, then `java -jar target/jcstress.jar -t PublicationTest` on x86 and on an ARM64 machine.

# Related articles

- [Reproducing reordering bugs with jcstress on ARM and x86](https://www.geekyhacker.com/reproducing-reordering-bugs-with-jcstress-on-arm/)

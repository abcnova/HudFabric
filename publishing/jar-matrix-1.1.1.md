# HudFabric 1.1.1 release JAR matrix

The groups below were derived by building each Minecraft target independently, then comparing every JAR entry except fabric.mod.json and the manifest. Language JSON objects are compared by their key/value content because JSON object key order has no runtime meaning.

| Group | Minecraft versions | JAR |
| --- | --- | --- |
| 1 | 1.21–1.21.1 | HudFabric-1.1.1-1-1.21-1.21.1.jar |
| 2 | 1.21.2–1.21.5 | HudFabric-1.1.1-2-1.21.2-1.21.5.jar |
| 3 | 1.21.6 | HudFabric-1.1.1-3-1.21.6.jar |
| 4 | 1.21.7 | HudFabric-1.1.1-4-1.21.7.jar |
| 5 | 1.21.8 | HudFabric-1.1.1-5-1.21.8.jar |
| 6 | 1.21.9–1.21.10 | HudFabric-1.1.1-6-1.21.9-1.21.10.jar |
| 7 | 1.21.11 | HudFabric-1.1.1-7-1.21.11.jar |
| 8 | 26.1–26.1.2 | HudFabric-1.1.1-8-26.1-26.1.2.jar |
| 9 | 26.2 | HudFabric-1.1.1-9-26.2.jar |
| 10 | 26.3 | HudFabric-1.1.1-10-26.3.jar |
| 11 | 26.4–26.4.1 | HudFabric-1.1.1-11-26.4-26.4.1.jar |

The 1.21 and 1.21.1 builds differ only in the ordering of keys in the German and Spanish translation JSON files. Those objects have identical key/value content, so group 1 uses the 1.21.1 metadata range for both. The same was true for 1.21.6, 1.21.7 and 1.21.8 code/assets fingerprints, while 26.4 and 26.4.1 match byte-for-byte outside version metadata. See artifacts/1.1.1/verification.json and SHA256SUMS.txt.

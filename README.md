# Warrior Pig Mod (Forge 1.20.1)

## How to Build the `.jar`
1. Make sure you have **Java 17** installed.
2. Open this folder in **IntelliJ IDEA** (it will automatically import the Gradle project) OR open a terminal in this folder.
3. Run:
   - **Windows:** `gradle build` (or import in IntelliJ and run the `build` Gradle task)
   - **Mac/Linux:** `gradle build`
   *(Note: If you don't have Gradle installed globally, copy `gradlew`, `gradlew.bat`, and `gradle/wrapper/gradle-wrapper.jar` from the official Forge 1.20.1 MDK into this folder, then run `./gradlew build`.)*
4. Find your compiled mod at `build/libs/warriorpig-1.0.0.jar` and drop it into `.minecraft/mods`.

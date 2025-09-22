# Spotless Formatter

AraFinder uses the Spotless formatter, using the Google AOSP style, minus javadocs, string reflow and import order.

## Checking formatting:
The format of your code can be checked with `gradle spotlessCheck`. This will give you a summary of if your code passes
the format requirements or not, and if so which files have problems.

## Applying formatting:
Unlike Checkstyle, Spotless can fix formatting problems for you! Just run `gradle spotlessApply`. This will fix all
formatting errors in your code automatically. It is recommended to do this before pushing.

## Automatically format before push
If you find that you regularly forget to format before push, you can run `gradlew spotlessInstallGitPrePushHook` to
install a hook to git that will detect when you try to push badly formatted code, abort the push, fix it for you and
let you commit the formatting changes.

## Ignoring format errors
If you have some code that looks much worse with the formatter formatting applied then you can tell the formatter to
ignore it using `spotless:off` and `spotless:on` comments, like so:
```java
public String toString() {
    // spotless:off
    return "Thing["
            + "thing=" + this.thing
            + ", otherThing=" + this.otherThing;
    // spotless:on
}
```


## Further Reading
For more information see the spotless-gradle readme: https://github.com/diffplug/Spotless/tree/main/plugin-gradle
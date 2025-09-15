# Annotations

We use JetBrain's Annotations for better static analysis of our code.
This provides an overview of some of the annotations and their uses. For full descriptions of them see their javadocs.

The annotations used the most are the [Nullability](#nullability) ones, however [@Contract](#contract), [@Range](#range)
and [@Unmodifiable](#unmodifible-and-unmodifiableview) may also be useful.
The library does provide more annotations (such as ApiStatus, Nls, VisibleForTesting) which you can use if you so wish, 
but they are not likely to be used and as such not documented here.

## @Unmodifible and @UnmodifiableView
Indicates that the returned collection is not modifiable and should not be attempted to be modified.
The View variant indicates that the collection may still be modified by an external source, and this is just an
unmodifiable view of that other collection. See javadocs of `Collections.unmodifiableCollection(Collection)` for more
info on an unmodifiable view is.

For example:
```java
@Unmodifiable
private List<String> getDefaultArgs() {
    return List.of("-Xmx4G", "-Dmixin.debug.export=true", "nogui");
}

@UnmodifiableView
private List<String> queryArgs() {
    return Collections.unmodifiableList(currentArgs);
}
```
## @Range
Indicates that the range of a number type (`int`, `float`, `Integer` ect) will always be within the provided bounds.
Both from and to are inclusive
For example:
```java
enum State {
    GO, PAUSE, STOP;
    @Range(from = 0, to = 2)
    int getOrdinal() {/* ... */}
    
    static State getFrom(@Range(from = 0, to = 2) int ordinal) {/* ... */}
}
```

## Nullability
Tells you something about if a method should/could return null or if a field/parameter/variable could/should be null.
Note these annotations should never be used on primitive types such as `int`, `boolean` or `float` because primitives
cannot be null.

### @Nullable

Used to mark when something can be null and should always be checked for nullability before use.

### @NotNull
The opposite of @Nullable, used when something can/should never be null.

### @NotNullByDefault
An annotation that can be applied to a class or package (in the package-info.java file, see
[Why is package-info.java useful](https://stackoverflow.com/questions/22095487/why-is-package-info-java-useful)) to mark
that no method, field or parameter in that package or class will return, be or should be passed null.

### @UnknownNullability
For when you don't know if something will be null or not. This is the default state, so this should only be used when using
[`@NotNullByDefault`](#notnullbydefault) and something covered by that has an unknown nullability.

### Examples:

```java
@Nullable
public static SomeThing foobar(@Nullable Filter filter) {
    if (filter == null || filter.blocksAll())
        return null;
    return filter.filter(new SomeThing());
}
```
The method is @Nullable because it can return null, and the return value should be checked for nullability.
The `filter` parameter is @Nullable because `null` can be passed there.

If we remove the `filter == null` check from the method then IntelliJ warns about
`Method invocation 'blocksAll' may produce 'NullPointerException'` on the blocksAll call. Similarly, if you call the
method then immediately try to call a method on it, IntelliJ will warn you that the method may return null and that can
cause a NullPointerException.

However, if we change the @Nullable annotations out for @NotNull annotations, IntelliJ will generate two warnings.
One on `filter == null` for `Condition 'filter == null' is always 'false'` and one on `return null;` for
`'null' is returned by the method declared as @NotNull`

```java
@Nullable
private static Thing INSTANCE = null;

@NotNull
public static Thing get() {
    if (INSTANCE == null) INSTANCE = new Thing();
    return INSTANCE;
}
```
The field is @Nullable because it can be null sometimes, but the method is @NotNull, even though it returns
a @Nullable field, because it makes sure that the field always has a value in it before returning
(assuming no concurrency nonsense)

```java
@NotNull
public static String name;

static {
    if (Main.debug) name = "debug";
    else name = System.getProperty("user.name");
}
```
The field is marked as @NotNull to warn against people trying to modify it and accidentally set it to null. Trying to
do so results in `'null' is assigned to a variable that is annotated with @NotNull`.
Removing the initializer (the static block) also generates a warning: `Not-null fields must be initialized`.

Note that this example also goes to show how these annotations are not perfect. The example has no warnings, but if you
carefully read the javadoc of `System.getProperty` you will find it can return null sometimes! Be careful of gotchas like this
when interacting with external APIs that don't use nullability annotations, such as the built-in Java API.

## @Contract
We won't use this one much, and it requires a lot of explaining so if you want to learn about it properly, the javadoc for it is
**very** useful. This only goes over briefly the two main uses.

The first use is to define a set of guarantees for how a method behaves with its return value and parameters.
An example of a guarantee you might want to make is "returns null if both parameters are null". This would be done like so:
```java
@Nullable
@Contract("null,null->null")
public abstract String concat(String s1, String s2);
```
Now if you tried to implement this in the simple way, as just `return s1 + s2;` then IntelliJ would generate a warning:
`Contract clause 'null, null -> null' is violated`.

Note how the @Nullable annotation is included as well, as IntelliJ isn't quite smart enough to figure out that the
contract implies a nullable return value.

The other main use of @Contract is `@Contract(pure = true)` to define that the method has no side effects (or the inverse,
`pure = false`), so removing a call to it is safe (provided of course the return value is not required). Most common
situation of pure methods is getters, however you should not just throw this onto all getters as IntelliJ can infer that
already. Only use it where significant, ie a big method or a getter that isn't pure.

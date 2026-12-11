# Globs — instructions for AI coding agents

This project uses the **Globs framework** (`org.globsframework`). A `Glob` is a map-like object keyed by
`Field` instances of a `GlobType`, not a bean — the API looks unfamiliar at first. **Before writing or
changing any Globs code, read the cookbook of each module you use**: task-oriented examples in which every
snippet is executed by a test in the Globs repository, so they compile and run exactly as shown.

## Where the cookbooks are

- On GitHub, `doc/cookbook.md` in each module repository:
  - core (`globs`): <https://raw.githubusercontent.com/globsframework/globsframework/main/doc/cookbook.md>
  - JSON (`globs-gson`): <https://raw.githubusercontent.com/globsframework/globs-gson/main/doc/cookbook.md>
  - SQL (`globs-sql`): <https://raw.githubusercontent.com/globsframework/globs-db/main/doc/cookbook.md>
  - HTTP / OpenAPI (`globs-http`): <https://raw.githubusercontent.com/globsframework/globs-http/main/doc/cookbook.md>
  - XML (`globs-xml`): <https://raw.githubusercontent.com/globsframework/globs-xml/main/doc/cookbook.md>
  - CSV / Excel (`globs-csv`): <https://raw.githubusercontent.com/globsframework/globs-csv/main/doc/cookbook.md>
  - same pattern for every other module: `https://raw.githubusercontent.com/globsframework/<repo>/main/doc/cookbook.md`
- Offline, inside the jars in `~/.m2/repository`: each Globs jar and its `-sources.jar` bundle the
  cookbook under `META-INF/globs/cookbook.md`, e.g.
  `unzip -p ~/.m2/repository/org/globsframework/globs-gson/<version>/globs-gson-<version>-sources.jar META-INF/globs/cookbook.md`
- The class Javadoc of the entry points (`GlobType`, `GlobTypeBuilder`, `GlobRepository`, `GlobsGson`,
  `SqlService`, `HttpServerRegister`) also points to the cookbook.

## Pitfalls hit in practice

- Packages start with `org.globsframework.core`. `Field` is `org.globsframework.core.metamodel.fields.Field`
  (there is no `core.metamodel.Field`), and each module's annotations live in that module
  (`org.globsframework.sql.annotations.DbFieldName`, `org.globsframework.json.annotations.IsJsonContent`).
  A wrong — even unused — import breaks the build: leave it out.
- `GlobTypeBuilder.build()` returns the `GlobType` (there is no `get()`). Declare every field before
  `build()`, and reference another type through a `Supplier` (`() -> Other.TYPE`) so that the order of
  class initialisation does not matter.
- Annotations are Globs: `KeyField.ZERO` is a `Glob`, not a `KeyField`. To choose annotations at run time,
  collect them in a `List<Glob>` and pass `list.toArray(Glob[]::new)` to `declareXxxField(name, Glob...)`.
- `ChangeSetListener` has two methods (`globsChanged` and `globsReset`): write an anonymous class, not a
  lambda.
- `get` on an unset field returns `null` (check `isSet` when the distinction matters), and in JSON unset
  fields are simply absent from the output. `set(arrayField, array)` stores the array as given: do not
  mutate it afterwards.
- SQL: select something (`selectAll()` / `select(field)`) before `getQuery()`; `execute()` runs a query or a
  request (`apply()` before globs-sql 5.4.0), and both builders take `set(...)`; `createTable` does nothing on an existing
  table — use `addColumn` for missing columns.
- HTTP: an unknown path answers 403, not 404; a 201, any non-200 status with a JSON body, or a JSON array
  response needs a type annotated `HttpGlobResponse`; `addHeader` goes on the `OperationInfo`, not on the
  `Verb`.

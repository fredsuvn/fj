# Legacy issues

Known issues left over from earlier changes and not fixed yet.

## 1. `@SuppressWarnings("MissingSerialAnnotation")` cleanup is partial

- `docs/rules/CODE_RULES.md` 3.1 still says every exception suppresses the corresponding IDE inspection, but the
  example no longer shows the suppression.
- `FjInternalException` and `FjTester.NoThrows` no longer suppress, while `IOTestingException`, the core exceptions
  (`FjException`, `FjRuntimeException`, `AwaitingException`, `UnknownArrayTypeException`,
  `UnknownPrimitiveTypeException`, `UnknownTypeException`, `UnreachablePointException`, `UnsupportedEnvException`,
  `WrappedException`) and `TcpTest` still do.
- Fix: decide one policy and apply it in one pass, either restore the suppression in the two classes and the example,
  or drop the sentence from the rule and remove the annotation everywhere.

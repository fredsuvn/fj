# Coverage Exceptions

Approved exceptions to the 100% coverage requirement in `TEST_RULES` §4.2. Each entry identifies project-owned code
that is not required to have coverage and why. Imported code is outside the requirement and is not listed here.

| Module | Code | Reason |
| --- | --- | --- |
| `fj-core` | `space.sunqian.fj.utils.sql` and its subpackages | The SQL utilities are explicitly unfinished. |

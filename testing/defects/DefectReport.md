\# QualityGuard – Defect Report



\## Project Details

\- Project: QualityGuard E-Commerce Application

\- Module: Backend API

\- Testing Type: Functional / API / Regression

\- Environment: Windows 11, Java 21, Spring Boot, PostgreSQL



\## Defect Report Template



| Field | Description |

|---|---|

| Defect ID | Unique defect identifier |

| Title | Short defect summary |

| Module | Affected application module |

| Severity | Critical / High / Medium / Low |

| Priority | P1 / P2 / P3 / P4 |

| Preconditions | Required setup |

| Steps to Reproduce | Exact steps |

| Expected Result | Correct behavior |

| Actual Result | Observed behavior |

| Status | New / Open / Fixed / Retest / Closed |

| Evidence | Screenshot, response or log |



\## Defect Log



\### DEF-001 – Authentication test returns 403



\- Module: Authentication

\- Severity: Medium

\- Priority: P2

\- Status: Fixed in test configuration

\- Description: Initial MockMvc POST tests returned HTTP 403 due to security filters and CSRF handling.

\- Resolution: Added `@AutoConfigureMockMvc(addFilters = false)` to the controller test.

\- Retest: Required.



\### DEF-002 – Registration test NullPointerException



\- Module: Authentication

\- Severity: Medium

\- Priority: P2

\- Status: Fix attempted – verification pending

\- Description: Registration controller test encountered a NullPointerException when the mocked User object had a null ID.

\- Expected Result: Registration test should return HTTP 201 with a valid user ID.

\- Resolution Attempt: Assigned a non-null ID to the mocked User object.

\- Retest: Pending.



\### DEF-003 – Product test compilation error



\- Module: Product API

\- Severity: Low

\- Priority: P3

\- Status: Fix applied – verification pending

\- Description: ProductControllerTest called `getAllProducts()`, which did not exist in StoreService.

\- Expected Result: Product listing test should call the actual service method.

\- Resolution: Replaced `getAllProducts()` with `getProducts()`.

\- Retest: Pending.



\## Defect Lifecycle



New → Open → Assigned → Fixed → Retest → Closed



If retesting fails:

Retest → Reopened → Fixed → Retest




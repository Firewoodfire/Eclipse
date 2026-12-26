# Eclipse v1.3.8

## Added

- Added an OPPO Find X9s Pro (PME110) runtime profile adjustment for kernel build `gb1d12d482d76`, using the supplied `17.0.2.300` boot image and device log. The adjustment is applied to the existing `timer13` payload only when the device model matches PME110; other devices keep their existing profile values.
- Kept the existing Find N6 / OnePlus / OPPO profile table in the same `timer13` payload.

## Validation

- The profile constants were extracted offline from the supplied boot image.
- PME110 runtime escalation has not been verified. The package is for device testing; do not treat the static profile as proof of a successful root result.
- Release build completed with Android lint-vital tasks skipped because the lint artifact could not be downloaded from Google's Maven repository in this environment.

/**
 * Shared kernel: value objects, base exceptions and cross-cutting infrastructure (security, error handling)
 * used by every module. Declared OPEN, so other modules may use all of its sub-packages.
 */
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package com.monetra.monetra.shared;

import org.springframework.modulith.ApplicationModule;

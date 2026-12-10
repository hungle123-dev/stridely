/**
 * Shared kernel: vài kiểu nhỏ, ổn định mà mọi module dùng chung. Chỉ thêm khi có ít nhất hai module cần.
 *
 * <p>Module {@code OPEN}: các module khác được dùng package con ({@code shared.domain},
 * {@code shared.application}) mà không cần khai báo named interface.
 */
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package com.stridely.shared;

import org.springframework.modulith.ApplicationModule;

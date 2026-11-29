package com.agroruta.user.domain;

import java.time.Instant;

/** Un correo bloqueado por demasiados intentos fallidos de inicio de sesión, y hasta cuándo. */
public record BloqueoLogin(String email, int fallos, Instant hasta) {}

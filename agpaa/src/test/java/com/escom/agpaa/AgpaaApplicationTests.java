// package com.escom.agpaa;
//
// import com.escom.agpaa.services.ReglasNegocio;
// import org.junit.jupiter.api.Test;
//
// import java.time.LocalTime;
//
// import static org.junit.jupiter.api.Assertions.assertFalse;
// import static org.junit.jupiter.api.Assertions.assertTrue;
//
// /**
//  * Pruebas unitarias de reglas de negocio (no requieren base de datos).
//  */
// class AgpaaApplicationTests {
//
//     @Test
//     void bloqueQueCruzaRecesoMatutinoSeRechaza() {
//         assertTrue(ReglasNegocio.bloqueEnReceso(LocalTime.of(9, 0)));   // 09:00–10:30
//         assertTrue(ReglasNegocio.bloqueEnReceso(LocalTime.of(10, 0)));  // inicia en receso
//     }
//
//     @Test
//     void bloqueQueCruzaRecesoVespertinoSeRechaza() {
//         assertTrue(ReglasNegocio.bloqueEnReceso(LocalTime.of(16, 30))); // 16:30–18:00
//         assertTrue(ReglasNegocio.bloqueEnReceso(LocalTime.of(17, 30)));
//     }
//
//     @Test
//     void bloquesValidosSeAceptan() {
//         assertFalse(ReglasNegocio.bloqueEnReceso(LocalTime.of(7, 0)));   // 07:00–08:30
//         assertFalse(ReglasNegocio.bloqueEnReceso(LocalTime.of(8, 30)));  // 08:30–10:00
//         assertFalse(ReglasNegocio.bloqueEnReceso(LocalTime.of(10, 30))); // 10:30–12:00
//         assertFalse(ReglasNegocio.bloqueEnReceso(LocalTime.of(16, 0)));  // 16:00–17:30
//         assertFalse(ReglasNegocio.bloqueEnReceso(LocalTime.of(18, 0)));  // 18:00–19:30
//     }
// }
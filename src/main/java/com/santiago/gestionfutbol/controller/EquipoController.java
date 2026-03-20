package com.santiago.gestionfutbol.controller;

import com.santiago.gestionfutbol.Equipo;
import com.santiago.gestionfutbol.Partido;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class EquipoController {

    private List<Equipo> equipos = new ArrayList<>();
    private List<Partido> partidos = new ArrayList<>();

    @GetMapping("/equipos")
    public List<Equipo> obtenerEquipos() {
        return equipos;
    }

    private String validarEquipo(Equipo equipo) {
        if (equipo.getNombre() == null || equipo.getNombre().isEmpty()) {
            return "El nombre del equipo es obligatorio";
        }

        for (Equipo e : equipos) {
            if (e.getNombre().equalsIgnoreCase(equipo.getNombre())) {
                return "El equipo ya existe";
            }
        }

        return null;
    }

    @PostMapping("/equipos")
    public ResponseEntity<String> crearEquipo(@RequestBody Equipo equipo) {

        String error = validarEquipo(equipo);

        if (error != null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }

        equipos.add(equipo);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Equipo creado correctamente");
    }

    @GetMapping("/partidos")
    public List<Partido> obtenerPartidos() {
        return partidos;
    }

    private Equipo buscarEquipoPorNombre(String nombre) {
        for (Equipo equipo : equipos) {
            if (equipo.getNombre().equalsIgnoreCase(nombre)) {
                return equipo;
            }
        }
        return null;
    }

    private String validarPartido(Partido partido) {

        if (partido.getEquipoLocal() == null || partido.getEquipoVisitante() == null) {
            return "Los nombres de los equipos son obligatorios";
        }

        if (partido.getEquipoLocal().equalsIgnoreCase(partido.getEquipoVisitante())) {
            return "Un equipo no puede jugar contra sí mismo";
        }

        if (partido.getGolesLocal() < 0 || partido.getGolesVisitante() < 0) {
            return "Los goles no pueden ser negativos";
        }

        return null;
    }

    @PostMapping("/partidos")
    public ResponseEntity<String> registrarPartido(@RequestBody Partido partido) {

        String error = validarPartido(partido);
        if (error != null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }

        Equipo local = buscarEquipoPorNombre(partido.getEquipoLocal());
        Equipo visitante = buscarEquipoPorNombre(partido.getEquipoVisitante());

        if (local == null || visitante == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body("Uno o ambos equipos no existen");
        }

        if (partido.getGolesLocal() > partido.getGolesVisitante()) {
            local.sumarPuntos(3);
        } else if (partido.getGolesLocal() < partido.getGolesVisitante()) {
            visitante.sumarPuntos(3);
        } else {
            local.sumarPuntos(1);
            visitante.sumarPuntos(1);
        }

        partidos.add(partido);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Partido registrado: " + partido.getEquipoLocal() + " vs " + partido.getEquipoVisitante());
    }

    @GetMapping("/tabla")
    public List<Equipo> obtenerTabla() {

        List<Equipo> copia = new ArrayList<>(equipos);

        copia.sort((e1, e2) -> e2.getPuntos() - e1.getPuntos());

        return copia;
    }
}
package com.alura.foro.hub.controller;

import com.alura.foro.hub.domain.curso.Curso;
import com.alura.foro.hub.domain.curso.CursoRepository;
import com.alura.foro.hub.domain.topico.*;
import com.alura.foro.hub.domain.usuario.Usuario;
import com.alura.foro.hub.domain.usuario.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

        @Autowired
        private TopicoRepository topicoRepository;

        @Autowired
        private UsuarioRepository usuarioRepository;

        @Autowired
        private CursoRepository cursoRepository;

        @PostMapping
        public ResponseEntity<DatosDetalleTopico> registrarTopico(
                        @RequestBody @Valid DatosRegistroTopico datosRegistroTopico,
                        UriComponentsBuilder uriComponentsBuilder) {
                // Validar si ya existe un tópico con el mismo título y mensaje
                Optional<Topico> topicoDuplicado = topicoRepository.findByTituloAndMensaje(datosRegistroTopico.titulo(),
                                datosRegistroTopico.mensaje());
                if (topicoDuplicado.isPresent()) {
                        return ResponseEntity.badRequest().build(); // O una excepción personalizada con código 400
                }

                var autor = usuarioRepository.findById(datosRegistroTopico.autorId())
                                .orElseThrow(() -> new IllegalArgumentException("Autor no encontrado"));
                var curso = cursoRepository.findById(datosRegistroTopico.cursoId())
                                .orElseThrow(() -> new IllegalArgumentException("Curso no encontrado"));

                Topico topico = new Topico(
                                null,
                                datosRegistroTopico.titulo(),
                                datosRegistroTopico.mensaje(),
                                LocalDateTime.now(),
                                StatusTopico.NO_RESPONDIDO,
                                autor,
                                curso);
                topicoRepository.save(topico);

                DatosDetalleTopico datosDetalleTopico = new DatosDetalleTopico(topico);
                URI url = uriComponentsBuilder.path("/topicos/{id}").buildAndExpand(topico.getId()).toUri();
                return ResponseEntity.created(url).body(datosDetalleTopico);
        }

        @GetMapping
        public ResponseEntity<Page<DatosListadoTopico>> listadoTopicos(
                        @PageableDefault(size = 10, sort = "fechaCreacion", direction = org.springframework.data.domain.Sort.Direction.ASC) Pageable paginacion) {
                return ResponseEntity.ok(topicoRepository.findAll(paginacion).map(DatosListadoTopico::new));
        }

        @GetMapping("/{id}")
        public ResponseEntity<DatosDetalleTopico> retornaDatosTopico(@PathVariable Long id) {
                Optional<Topico> topicoOptional = topicoRepository.findById(id);
                if (topicoOptional.isPresent()) {
                        return ResponseEntity.ok(new DatosDetalleTopico(topicoOptional.get()));
                } else {
                        return ResponseEntity.notFound().build();
                }
        }

        @PutMapping("/{id}")
        public ResponseEntity<DatosDetalleTopico> actualizarTopico(
                        @PathVariable Long id,
                        @RequestBody @Valid DatosActualizarTopico datosActualizarTopico) {

                Optional<Topico> topicoOptional = topicoRepository.findById(id);
                if (topicoOptional.isPresent()) {
                        Topico topico = topicoOptional.get();
                        Usuario autor = datosActualizarTopico.autorId() != null
                                        ? usuarioRepository.findById(datosActualizarTopico.autorId()).orElse(null)
                                        : null;
                        Curso curso = datosActualizarTopico.cursoId() != null
                                        ? cursoRepository.findById(datosActualizarTopico.cursoId()).orElse(null)
                                        : null;

                        topico.actualizarDatos(datosActualizarTopico, autor, curso);
                        topicoRepository.save(topico);
                        return ResponseEntity.ok(new DatosDetalleTopico(topico));
                } else {
                        return ResponseEntity.notFound().build();
                }
        }

        @DeleteMapping("/{id}")
        public ResponseEntity<Void> eliminarTopico(@PathVariable Long id) {
                Optional<Topico> topicoOptional = topicoRepository.findById(id);
                if (topicoOptional.isPresent()) {
                        topicoRepository.deleteById(id);
                        return ResponseEntity.noContent().build();
                } else {
                        return ResponseEntity.notFound().build();
                }
        }
}

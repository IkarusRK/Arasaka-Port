package com.AnotherFall.Arasaka.Controller;

import com.AnotherFall.Arasaka.Registry.Classe;
import com.AnotherFall.Arasaka.Registry.CidadaoService;
import com.AnotherFall.Arasaka.Registry.NivelAcesso;
import com.AnotherFall.Arasaka.Registry.dto.CidadaoRequestDTO;
import com.AnotherFall.Arasaka.Registry.dto.CidadaoResponseDTO;
import com.AnotherFall.Arasaka.Registry.dto.RegistryStatsDTO;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/cidadaos")
public class CidadaoController {

    private final CidadaoService cidadaoService;

    public CidadaoController(CidadaoService cidadaoService) {
        this.cidadaoService = cidadaoService;
    }

    @GetMapping
    public List<CidadaoResponseDTO> listarTodos() {
        return cidadaoService.listarTodos();
    }

    @GetMapping("/stats")
    public RegistryStatsDTO estatisticas() {
        return cidadaoService.obterEstatisticas();
    }

    @GetMapping("/search")
    public List<CidadaoResponseDTO> buscar(@RequestParam(defaultValue = "") String query) {
        return cidadaoService.buscarPorNomeOuHwid(query);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CidadaoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(cidadaoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<CidadaoResponseDTO> salvar(@Valid @RequestBody CidadaoRequestDTO request) {
        CidadaoResponseDTO criado = cidadaoService.registrar(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(criado.id())
                .toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CidadaoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody CidadaoRequestDTO request) {
        return ResponseEntity.ok(cidadaoService.atualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        cidadaoService.deletar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/classe/{classe}")
    public List<CidadaoResponseDTO> buscarPorClasse(@PathVariable Classe classe) {
        return cidadaoService.buscarPorClasse(classe);
    }

    @GetMapping("/nivel/{nivel}")
    public List<CidadaoResponseDTO> buscarPorNivel(@PathVariable NivelAcesso nivel) {
        return cidadaoService.buscarPorNivel(nivel);
    }

    @GetMapping("/filtro")
    public List<CidadaoResponseDTO> buscarPorClasseOuNivel(
            @RequestParam Classe classe,
            @RequestParam NivelAcesso nivel) {
        return cidadaoService.buscarPorClasseOuNivel(classe, nivel);
    }
}

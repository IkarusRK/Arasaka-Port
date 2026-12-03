package com.AnotherFall.Arasaka.Registry;

import com.AnotherFall.Arasaka.Exception.ResourceNotFoundException;
import com.AnotherFall.Arasaka.Registry.dto.CidadaoRequestDTO;
import com.AnotherFall.Arasaka.Registry.dto.CidadaoResponseDTO;
import com.AnotherFall.Arasaka.Registry.dto.RegistryStatsDTO;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CidadaoService {

    private final CidadaoRepository cidadaoRepository;

    public CidadaoService(CidadaoRepository cidadaoRepository) {
        this.cidadaoRepository = cidadaoRepository;
    }

    @Transactional
    public CidadaoResponseDTO registrar(CidadaoRequestDTO dto) {
        Cidadao cidadao = new Cidadao();
        aplicarDados(cidadao, dto);
        cidadao.setHwidSoc(gerarHwidUnico(dto.modeloSoc(), dto.criadoraSoc()));
        cidadao.setRole("ROLE_USER");

        Cidadao salvo = cidadaoRepository.save(cidadao);
        return CidadaoResponseDTO.fromEntity(salvo);
    }

    @Transactional
    public CidadaoResponseDTO atualizar(Long id, CidadaoRequestDTO dto) {
        Cidadao existente = cidadaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo com ID " + id + " não encontrado."));

        aplicarDados(existente, dto);
        Cidadao atualizado = cidadaoRepository.save(existente);
        return CidadaoResponseDTO.fromEntity(atualizado);
    }

    @Transactional
    public void deletar(Long id) {
        if (!cidadaoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Ativo com ID " + id + " não encontrado.");
        }
        cidadaoRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public CidadaoResponseDTO buscarPorId(Long id) {
        Cidadao cidadao = cidadaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo com ID " + id + " não encontrado."));
        return CidadaoResponseDTO.fromEntity(cidadao);
    }

    @Transactional(readOnly = true)
    public List<CidadaoResponseDTO> listarTodos() {
        return cidadaoRepository.findAll()
                .stream()
                .map(CidadaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CidadaoResponseDTO> buscarPorNomeOuHwid(String query) {
        if (query == null || query.isBlank()) {
            return listarTodos();
        }
        String termo = query.trim();
        return cidadaoRepository.findByNomeContainingIgnoreCaseOrHwidSocIgnoreCase(termo, termo)
                .stream()
                .map(CidadaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CidadaoResponseDTO> buscarPorClasse(Classe classe) {
        return cidadaoRepository.findByClasse(classe)
                .stream()
                .map(CidadaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CidadaoResponseDTO> buscarPorNivel(NivelAcesso nivel) {
        return cidadaoRepository.findByNivelAcesso(nivel)
                .stream()
                .map(CidadaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CidadaoResponseDTO> buscarPorClasseOuNivel(Classe classe, NivelAcesso nivel) {
        return cidadaoRepository.findByClasseOrNivelAcesso(classe, nivel)
                .stream()
                .map(CidadaoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public RegistryStatsDTO obterEstatisticas() {
        List<Cidadao> todos = cidadaoRepository.findAll();
        long nivelRestrito = todos.stream()
                .filter(c -> c.getNivelAcesso() == NivelAcesso.MILITAR || c.getNivelAcesso() == NivelAcesso.REALEZA)
                .count();

        Map<String, Long> porFabricante = new LinkedHashMap<>();
        for (CriadoraSOC fab : CriadoraSOC.values()) {
            porFabricante.put(fab.name(), 0L);
        }
        Map<String, Long> porNivel = new LinkedHashMap<>();
        for (NivelAcesso nivel : NivelAcesso.values()) {
            porNivel.put(nivel.name(), 0L);
        }

        for (Cidadao c : todos) {
            if (c.getCriadoraSoc() != null) {
                porFabricante.merge(c.getCriadoraSoc().name(), 1L, Long::sum);
            }
            if (c.getNivelAcesso() != null) {
                porNivel.merge(c.getNivelAcesso().name(), 1L, Long::sum);
            }
        }

        return new RegistryStatsDTO(todos.size(), nivelRestrito, porFabricante, porNivel);
    }

    private static void aplicarDados(Cidadao target, CidadaoRequestDTO dto) {
        target.setNome(dto.nome().trim());
        target.setIdade(dto.idade());
        target.setModeloSoc(dto.modeloSoc().trim());
        target.setCriadoraSoc(dto.criadoraSoc());
        target.setClasse(dto.classe());
        target.setNivelAcesso(dto.nivelAcesso());
        target.setCaminhoFoto(dto.caminhoFoto() == null || dto.caminhoFoto().isBlank()
                ? null
                : dto.caminhoFoto().trim());
    }

    private String gerarHwidUnico(String modeloSoc, CriadoraSOC criadoraSoc) {
        for (int tentativa = 0; tentativa < 5; tentativa++) {
            String hwid = HwidGenerator.gerar(modeloSoc, criadoraSoc);
            if (!cidadaoRepository.existsByHwidSoc(hwid)) {
                return hwid;
            }
        }
        throw new IllegalStateException("Não foi possível gerar um HWID único após múltiplas tentativas.");
    }
}

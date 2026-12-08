package br.com.giovanni.projetotg.service;

import br.com.giovanni.projetotg.dto.*;
import br.com.giovanni.projetotg.enums.Papeis;
import br.com.giovanni.projetotg.exception.UserDeletedException;
import br.com.giovanni.projetotg.model.Mercado;
import br.com.giovanni.projetotg.model.Produto;
import br.com.giovanni.projetotg.model.Usuario;
import br.com.giovanni.projetotg.repository.MercadoRepository;
import br.com.giovanni.projetotg.repository.ProdutoRepository;
import br.com.giovanni.projetotg.repository.UsuarioRepository;
import br.com.giovanni.projetotg.repository.VotoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class GerenciaProdutos {
    private final ProdutoRepository produtoRepository;
    private final MercadoRepository mercadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final VotoRepository votoRepository;

    public GerenciaProdutos(ProdutoRepository produtoRepository, MercadoRepository mercadoRepository, UsuarioRepository usuarioRepository, VotoRepository votoRepository) {
        this.produtoRepository = produtoRepository;
        this.mercadoRepository = mercadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.votoRepository = votoRepository;
    }

    private ProdutoDtoResponse toResponse(Produto p) {
        UsuarioDtoSummary u = p.getUsuario() == null ? new UsuarioDtoSummary("Usuário deletado") : new UsuarioDtoSummary(p.getUsuario().getNome());
        return new ProdutoDtoResponse(p.getNome(), p.getValor(), p.getId(), new MercadoDtoSummary(p.getMercado().getNome(), p.getMercado().getId()), u, p.getTotalCorreto(), p.getTotalIncorreto(), p.getVistoEm(), p.getCriadoEm(), p.getEditadoEm());
    }

    public List<ProdutoDtoResponse> getProdutos(String nome) {
        List<ProdutoDtoResponse> response;
        List<Produto> produtos;
        if (nome != null) {
            produtos = produtoRepository.findByNomeContainingIgnoreCase(nome);
        } else {
            produtos = produtoRepository.findAll();
        }
        response = produtos.stream().map(this::toResponse).collect(Collectors.toList());
        return response;
    }

    public ProdutoDtoResponse novoProduto(NovoProdutoDtoRequest dtoRequest) {
        if (dtoRequest.nome() == null || dtoRequest.nome().isBlank()) {
            throw new IllegalArgumentException("Nome não pode ser vazio!");
        }
        if (dtoRequest.valor() == null || dtoRequest.valor() < 0) {
            throw new IllegalArgumentException("Valor deve ser informado e não pode ser negativo!");
        }
        UUID usuarioId = UUID.fromString(Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName());
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado"));
        Mercado mercado = mercadoRepository.findById(dtoRequest.idMercado()).orElseThrow(() -> new EntityNotFoundException("Mercado não encontrado"));
        Instant agora = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        Instant vistoEm = dtoRequest.vistoEm() != null ? dtoRequest.vistoEm() : agora;
        if (vistoEm.isAfter(agora)) {
            throw new IllegalArgumentException("A data da postagem não pode ser posterior à data atual!");
        }
        Produto produto = new Produto(dtoRequest.nome(), dtoRequest.valor(), mercado, usuario, vistoEm, agora);
        produtoRepository.save(produto);
        return toResponse(produto);
    }

    @Transactional
    public ProdutoDtoResponse editarProduto(EditarProdutoDtoRequest dtoRequest, long id) {
        UUID usuarioId = UUID.fromString(Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName());
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado!"));
        Produto produto = produtoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Produto não encontrado!"));
        Double novoValor = dtoRequest.valor();
        Instant novoVistoEm = dtoRequest.vistoEm();

        if (produto.getUsuario() == null) {
            throw new UserDeletedException("Usuário dono do produto deletado. Não é permitido editar produto sem dono");
        }
        if (!produto.getUsuario().getId().equals(usuario.getId())) {
            throw new AccessDeniedException("Você não tem permissão para editar este produto!");
        }

        if (novoValor != null && novoValor < 0) {
            throw new IllegalArgumentException("Valor não pode ser negativo!");
        }

        Instant agora = Instant.now().truncatedTo(ChronoUnit.MILLIS);
        if (novoVistoEm != null) {
            if (novoVistoEm.isAfter(agora)) {
                throw new IllegalArgumentException("A nova data não pode ser posterior à data atual!");
            }
            if (novoVistoEm.isBefore(produto.getVistoEm())) {
                throw new IllegalArgumentException("A nova data não pode ser anterior à data em que o produto foi visto!");
            }
        }

        boolean mudouValor = novoValor != null && !novoValor.equals(produto.getValor());
        boolean mudouVisto = novoVistoEm != null && !novoVistoEm.equals(produto.getVistoEm());
        if (!mudouValor && !mudouVisto) {
            throw new IllegalArgumentException("Nenhuma alteração foi identificada. Modifique pelo menos um campo antes de salvar!");
        }

        if (mudouValor) produto.setValor(novoValor);
        if (mudouVisto) produto.setVistoEm(novoVistoEm);
        produto.setEditadoEm(agora);

        produto.setTotalIncorreto(0);
        produto.setTotalCorreto(0);
        votoRepository.deleteByProdutoId(produto.getId());

        produtoRepository.save(produto);
        return toResponse(produto);
    }

    public void deletarProduto(long id) {
        UUID usuarioId = UUID.fromString(Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getName());
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado!"));
        Produto produto = produtoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Produto não encontrado!"));
        if (produto.getUsuario() == null && !usuario.getPapel().equals(Papeis.ADMIN)) {
            throw new UserDeletedException("Usuário dono do produto deletado. Você não tem permissão para deletar este produto");
        }
        if (!usuario.getPapel().equals(Papeis.ADMIN) && !produto.getUsuario().getId().equals(usuario.getId())) {
            throw new AccessDeniedException("Você não tem permissão para deletar este produto");
        }
        produtoRepository.deleteById(id);
    }

    public ProdutoDtoResponse buscarProduto(long id) {
        Produto p = produtoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Produto não encontrado!"));
        return toResponse(p);
    }

    public List<ProdutoDtoResponse> buscarProdutosPorMercado(long id) {
        Mercado mercado = mercadoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Mercado não encontrado!"));
        List<Produto> produtos = produtoRepository.findByMercado(mercado);
        return produtos.stream().map(this::toResponse).collect(Collectors.toList());
    }

    public List<ProdutoDtoResponse> buscarProdutosPorUsuario(UUID id) {
        Usuario usuario = usuarioRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado!"));
        List<Produto> produtos = produtoRepository.findByUsuario(usuario);
        return produtos.stream().map(this::toResponse).collect(Collectors.toList());
    }
}

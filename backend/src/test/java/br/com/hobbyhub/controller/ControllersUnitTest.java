package br.com.hobbyhub.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.hobbyhub.dto.CadastrarUsuarioFormDTO;
import br.com.hobbyhub.dto.EditarPerfilDTO;
import br.com.hobbyhub.dto.EditarPerfilFormDTO;
import br.com.hobbyhub.dto.ManterPostsFormDTO;
import br.com.hobbyhub.dto.ManterTagDTO;
import br.com.hobbyhub.dto.ManterTagFormDTO;
import br.com.hobbyhub.dto.PostViewDTO;
import br.com.hobbyhub.dto.PostarFormDTO;
import br.com.hobbyhub.dto.PostarTagViewDTO;
import br.com.hobbyhub.dto.VisualizarPerfilDTO;
import br.com.hobbyhub.model.TipoDeTag;
import br.com.hobbyhub.service.CadastrarUsuarioService;
import br.com.hobbyhub.service.EditarPerfilService;
import br.com.hobbyhub.service.ManterPostsService;
import br.com.hobbyhub.service.ManterTagsService;
import br.com.hobbyhub.service.PostarService;
import br.com.hobbyhub.service.VisualizarPerfilService;
import br.com.hobbyhub.service.VisualizarPostService;
import br.com.hobbyhub.utils.MidiaService;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.web.csrf.CsrfToken;

class ControllersUnitTest {

    @Test
    void cadastrarUsuarioJsonDelegatesToService() {
        CadastrarUsuarioService service = mock(CadastrarUsuarioService.class);
        CadastrarUsuarioController controller = new CadastrarUsuarioController(service);
        CadastrarUsuarioFormDTO form = mock(CadastrarUsuarioFormDTO.class);

        assertThat(controller.cadastrar(form).getStatusCode().value()).isEqualTo(201);
        verify(service).cadastrar(form);
    }

    @Test
    void cadastrarUsuarioComFotoDelegatesToService() {
        CadastrarUsuarioService service = mock(CadastrarUsuarioService.class);
        CadastrarUsuarioController controller = new CadastrarUsuarioController(service);
        CadastrarUsuarioFormDTO form = mock(CadastrarUsuarioFormDTO.class);
        MockMultipartFile foto = new MockMultipartFile("foto", "perfil.png", "image/png", new byte[] {1});

        assertThat(controller.cadastrarComFoto(form, foto).getStatusCode().value()).isEqualTo(201);
        verify(service).cadastrar(form, foto);
    }

    @Test
    void carregarPerfilUsaEmailDoPrincipal() {
        EditarPerfilService service = mock(EditarPerfilService.class);
        EditarPerfilController controller = new EditarPerfilController(service);
        Principal principal = principal("ana.teste@example.invalid");
        EditarPerfilDTO esperado = mock(EditarPerfilDTO.class);
        when(service.carregar("ana.teste@example.invalid")).thenReturn(esperado);

        assertThat(controller.carregar(principal)).isSameAs(esperado);
        verify(service).carregar("ana.teste@example.invalid");
    }

    @Test
    void editarPerfilUsaEmailDoPrincipal() {
        EditarPerfilService service = mock(EditarPerfilService.class);
        EditarPerfilController controller = new EditarPerfilController(service);
        EditarPerfilFormDTO form = mock(EditarPerfilFormDTO.class);
        Principal principal = principal("ana.teste@example.invalid");
        EditarPerfilDTO esperado = mock(EditarPerfilDTO.class);
        when(service.editar("ana.teste@example.invalid", form)).thenReturn(esperado);

        assertThat(controller.editar(form, principal)).isSameAs(esperado);
        verify(service).editar("ana.teste@example.invalid", form);
    }

    @Test
    void atualizarFotoPerfilUsaEmailDoPrincipal() {
        EditarPerfilService service = mock(EditarPerfilService.class);
        EditarPerfilController controller = new EditarPerfilController(service);
        MockMultipartFile foto = new MockMultipartFile("foto", "perfil.png", "image/png", new byte[] {1});
        Principal principal = principal("ana.teste@example.invalid");
        EditarPerfilDTO esperado = mock(EditarPerfilDTO.class);
        when(service.atualizarFoto("ana.teste@example.invalid", foto)).thenReturn(esperado);

        assertThat(controller.atualizarFoto(foto, principal)).isSameAs(esperado);
        verify(service).atualizarFoto("ana.teste@example.invalid", foto);
    }

    @Test
    void editarPostUsaIdEAutorAutenticado() {
        ManterPostsService service = mock(ManterPostsService.class);
        ManterPostsController controller = new ManterPostsController(service);
        ManterPostsFormDTO form = mock(ManterPostsFormDTO.class);
        Principal principal = principal("ana.teste@example.invalid");
        PostViewDTO esperado = mock(PostViewDTO.class);
        when(service.editar(8L, form, "ana.teste@example.invalid")).thenReturn(esperado);

        assertThat(controller.editar(8L, form, principal)).isSameAs(esperado);
        verify(service).editar(8L, form, "ana.teste@example.invalid");
    }

    @Test
    void excluirPostRetorna204() {
        ManterPostsService service = mock(ManterPostsService.class);
        ManterPostsController controller = new ManterPostsController(service);
        Principal principal = principal("ana.teste@example.invalid");

        assertThat(controller.excluir(8L, principal).getStatusCode().value()).isEqualTo(204);
        verify(service).excluir(8L, "ana.teste@example.invalid");
    }

    @Test
    void listarTagsAdministrativasUsaUsuarioAutenticado() {
        ManterTagsService service = mock(ManterTagsService.class);
        ManterTagsController controller = new ManterTagsController(service);
        Principal principal = principal("admin.teste@example.invalid");
        List<ManterTagDTO> esperado = List.of(mock(ManterTagDTO.class));
        when(service.listar("admin.teste@example.invalid")).thenReturn(esperado);

        assertThat(controller.listar(principal)).isSameAs(esperado);
        verify(service).listar("admin.teste@example.invalid");
    }

    @Test
    void criarTagUsaUsuarioAutenticado() {
        ManterTagsService service = mock(ManterTagsService.class);
        ManterTagsController controller = new ManterTagsController(service);
        ManterTagFormDTO form = mock(ManterTagFormDTO.class);
        Principal principal = principal("admin.teste@example.invalid");
        ManterTagDTO esperado = mock(ManterTagDTO.class);
        when(service.criar(form, "admin.teste@example.invalid")).thenReturn(esperado);

        assertThat(controller.criar(form, principal)).isSameAs(esperado);
        verify(service).criar(form, "admin.teste@example.invalid");
    }

    @Test
    void editarTagUsaIdEUsuarioAutenticado() {
        ManterTagsService service = mock(ManterTagsService.class);
        ManterTagsController controller = new ManterTagsController(service);
        ManterTagFormDTO form = mock(ManterTagFormDTO.class);
        Principal principal = principal("admin.teste@example.invalid");
        ManterTagDTO esperado = mock(ManterTagDTO.class);
        when(service.editar(4L, form, "admin.teste@example.invalid")).thenReturn(esperado);

        assertThat(controller.editar(4L, form, principal)).isSameAs(esperado);
        verify(service).editar(4L, form, "admin.teste@example.invalid");
    }

    @Test
    void excluirTagUsaIdEUsuarioAutenticado() {
        ManterTagsService service = mock(ManterTagsService.class);
        ManterTagsController controller = new ManterTagsController(service);
        Principal principal = principal("admin.teste@example.invalid");

        controller.excluir(4L, principal);
        verify(service).excluir(4L, "admin.teste@example.invalid");
    }

    @Test
    void csrfRetornaNomeDoCabecalhoEToken() {
        PostarController controller = new PostarController(mock(PostarService.class));
        CsrfToken token = mock(CsrfToken.class);
        when(token.getHeaderName()).thenReturn("X-CSRF-TOKEN");
        when(token.getToken()).thenReturn("token-ficticio");

        assertThat(controller.csrf(token)).isEqualTo(Map.of("headerName", "X-CSRF-TOKEN", "token", "token-ficticio"));
    }

    @Test
    void listarTagsPublicacaoUsaTipoInformado() {
        PostarService service = mock(PostarService.class);
        PostarController controller = new PostarController(service);
        List<PostarTagViewDTO> esperado = List.of(mock(PostarTagViewDTO.class));
        when(service.listarTags(TipoDeTag.GERAL)).thenReturn(esperado);

        assertThat(controller.listarTags(TipoDeTag.GERAL)).isSameAs(esperado);
        verify(service).listarTags(TipoDeTag.GERAL);
    }

    @Test
    void publicarJsonRetorna201EUsaAutorAutenticado() {
        PostarService service = mock(PostarService.class);
        PostarController controller = new PostarController(service);
        PostarFormDTO form = mock(PostarFormDTO.class);
        Principal principal = principal("ana.teste@example.invalid");
        PostViewDTO esperado = mock(PostViewDTO.class);
        when(service.postar(form, "ana.teste@example.invalid", null)).thenReturn(esperado);

        ResponseEntity<PostViewDTO> resposta = controller.postar(form, principal);
        assertThat(resposta.getStatusCode().value()).isEqualTo(201);
        assertThat(resposta.getBody()).isSameAs(esperado);
        verify(service).postar(form, "ana.teste@example.invalid", null);
    }

    @Test
    void publicarComArquivoRetorna201EEncaminhaArquivo() {
        PostarService service = mock(PostarService.class);
        PostarController controller = new PostarController(service);
        PostarFormDTO form = mock(PostarFormDTO.class);
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "foto.png", "image/png", new byte[] {1});
        Principal principal = principal("ana.teste@example.invalid");
        PostViewDTO esperado = mock(PostViewDTO.class);
        when(service.postar(form, "ana.teste@example.invalid", arquivo)).thenReturn(esperado);

        ResponseEntity<PostViewDTO> resposta = controller.postarComArquivo(form, arquivo, principal);
        assertThat(resposta.getStatusCode().value()).isEqualTo(201);
        assertThat(resposta.getBody()).isSameAs(esperado);
        verify(service).postar(form, "ana.teste@example.invalid", arquivo);
    }

    @Test
    void visualizarPerfilUsaNomeEVisitanteAutenticado() {
        VisualizarPerfilService service = mock(VisualizarPerfilService.class);
        VisualizarPerfilController controller = new VisualizarPerfilController(service);
        Principal principal = principal("ana.teste@example.invalid");
        VisualizarPerfilDTO esperado = mock(VisualizarPerfilDTO.class);
        when(service.visualizar("bruno", "ana.teste@example.invalid")).thenReturn(esperado);

        assertThat(controller.visualizar("bruno", principal)).isSameAs(esperado);
        verify(service).visualizar("bruno", "ana.teste@example.invalid");
    }

    @Test
    void listarPostsEncaminhaAutorETagOpcional() {
        VisualizarPostService posts = mock(VisualizarPostService.class);
        VisualizarPostController controller = new VisualizarPostController(posts, mock(MidiaService.class));
        Principal principal = principal("ana.teste@example.invalid");
        List<PostViewDTO> esperado = List.of(mock(PostViewDTO.class));
        when(posts.listar("ana.teste@example.invalid", 5L)).thenReturn(esperado);

        assertThat(controller.listar(principal, 5L)).isSameAs(esperado);
        verify(posts).listar("ana.teste@example.invalid", 5L);
    }

    @Test
    void visualizarMidiaRetornaConteudoERecurso() {
        MidiaService midias = mock(MidiaService.class);
        VisualizarPostController controller = new VisualizarPostController(mock(VisualizarPostService.class), midias);
        Resource recurso = mock(Resource.class);
        when(midias.obterTipoConteudo("foto.png")).thenReturn(MediaType.IMAGE_PNG);
        when(midias.carregar("foto.png")).thenReturn(recurso);

        ResponseEntity<Resource> resposta = controller.visualizarMidia("foto.png");
        assertThat(resposta.getStatusCode().value()).isEqualTo(200);
        assertThat(resposta.getHeaders().getContentType()).isEqualTo(MediaType.IMAGE_PNG);
        assertThat(resposta.getBody()).isSameAs(recurso);
        verify(midias).obterTipoConteudo("foto.png");
        verify(midias).carregar("foto.png");
    }

    private static Principal principal(String nome) {
        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn(nome);
        return principal;
    }
}

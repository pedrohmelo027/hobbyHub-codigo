package br.com.hobbyhub.config;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.com.hobbyhub.model.Tag;
import br.com.hobbyhub.model.TipoDeTag;
import br.com.hobbyhub.model.Usuario;
import br.com.hobbyhub.repository.TagRepository;
import br.com.hobbyhub.repository.UsuarioRepository;

class DadosIniciaisTest {

    private final UsuarioRepository usuarios = mock(UsuarioRepository.class);
    private final TagRepository tags = mock(TagRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final DadosIniciais dadosIniciais = new DadosIniciais(usuarios, tags, encoder);

    @Test
    void desativaContaDemoExistenteSemApagarUsuario() {
        Usuario demo = new Usuario();
        demo.setId(42L);
        demo.setEmail("demo@hobbyhub.local");
        demo.setSenha("hash-antigo");
        Tag tag = mock(Tag.class);
        when(usuarios.findByEmail("demo@hobbyhub.local")).thenReturn(Optional.of(demo));
        when(tags.findByNomeAndTipo(anyString(), any(TipoDeTag.class))).thenReturn(Optional.of(tag));
        when(encoder.encode(anyString())).thenReturn("novo-hash");

        dadosIniciais.run();

        assertTrue(demo.getEmail().startsWith("demo-desativado-42@"));
        assertNotEquals("hash-antigo", demo.getSenha());
        verify(usuarios).save(demo);
    }

    @Test
    void naoCriaContaDemoQuandoNaoExiste() {
        Tag tag = mock(Tag.class);
        when(usuarios.findByEmail("demo@hobbyhub.local")).thenReturn(Optional.empty());
        when(tags.findByNomeAndTipo(anyString(), any(TipoDeTag.class))).thenReturn(Optional.of(tag));

        dadosIniciais.run();

        verify(usuarios, never()).save(any(Usuario.class));
    }
}

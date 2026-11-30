package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClientServiceImpl — Tests unitaires")
class ClientServiceImplTest {

    @Mock
    private IClientRepository clientRepository;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client clientValide;

    @BeforeEach
    void setUp() {
        clientValide = new Client();
        clientValide.setNom("Ben Salah");
        clientValide.setPrenom("Sami");
        clientValide.setEmail("sami@example.com");
        clientValide.setTelephone("20000000");
        clientValide.setNumPermis("TN-123456");
        clientValide.setDateInscription(LocalDate.of(2024, 1, 15));
    }

    // ===================================================================
    // check()
    // ===================================================================
    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true quand tous les champs obligatoires sont présents")
        void check_retourneTrue_quandChampsValides() {
            assertThat(clientService.check(clientValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false quand le nom est null")
        void check_retourneFalse_quandNomNull() {
            clientValide.setNom(null);
            assertThat(clientService.check(clientValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le prénom est vide")
        void check_retourneFalse_quandPrenomVide() {
            clientValide.setPrenom("");
            assertThat(clientService.check(clientValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand l'email est vide")
        void check_retourneFalse_quandEmailVide() {
            clientValide.setEmail("");
            assertThat(clientService.check(clientValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false quand le numéro de permis est null")
        void check_retourneFalse_quandNumPermisNull() {
            clientValide.setNumPermis(null);
            assertThat(clientService.check(clientValide, true)).isFalse();
        }
    }

    // ===================================================================
    // create()
    // ===================================================================
    @Nested
    @DisplayName("create()")
    class CreateTests {

        @Test
        @DisplayName("persiste le client quand les données sont valides")
        void create_persisteLeClient_quandDonneesValides() {
            Client saved = new Client();
            saved.setIdClient(1L);
            saved.setNom("Ben Salah");
            when(clientRepository.save(any(Client.class))).thenReturn(saved);

            Client result = clientService.create(clientValide);

            assertThat(result.getIdClient()).isEqualTo(1L);
            verify(clientRepository).save(clientValide);
        }

        @Test
        @DisplayName("lève IllegalArgumentException si l'id est déjà renseigné")
        void create_leveException_quandIdNonNull() {
            clientValide.setIdClient(2L);
            assertThatThrownBy(() -> clientService.create(clientValide))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("lève IllegalArgumentException si les données sont invalides")
        void create_leveException_quandDonneesInvalides() {
            clientValide.setEmail(null);
            assertThatThrownBy(() -> clientService.create(clientValide))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    // ===================================================================
    // findById()
    // ===================================================================
    @Nested
    @DisplayName("findById()")
    class FindByIdTests {

        @Test
        @DisplayName("retourne le client quand il existe")
        void findById_retourneLeClient_quandIlExiste() {
            clientValide.setIdClient(1L);
            when(clientRepository.findById(1L)).thenReturn(Optional.of(clientValide));

            Client result = clientService.findById(1L);

            assertThat(result).isEqualTo(clientValide);
        }

        @Test
        @DisplayName("lève ResourceNotFoundException si le client est absent")
        void findById_leveException_quandClientAbsent() {
            when(clientRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> clientService.findById(99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }

    // ===================================================================
    // findAll()
    // ===================================================================
    @Test
    @DisplayName("findAll() retourne la liste de tous les clients")
    void findAll_retourneTousLesClients() {
        when(clientRepository.findAll()).thenReturn(List.of(clientValide));

        assertThat(clientService.findAll()).hasSize(1);
    }

    // ===================================================================
    // update()
    // ===================================================================
    @Test
    @DisplayName("update() met à jour les champs du client existant")
    void update_metsAJourLeClient() {
        Client existant = new Client();
        existant.setIdClient(1L);
        existant.setNom("Ancien");
        existant.setPrenom("Prenom");
        existant.setEmail("old@email.com");
        existant.setNumPermis("OLD-000");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        Client result = clientService.update(1L, clientValide);

        assertThat(result.getNom()).isEqualTo("Ben Salah");
        assertThat(result.getEmail()).isEqualTo("sami@example.com");
    }

    // ===================================================================
    // deleteById()
    // ===================================================================
    @Nested
    @DisplayName("deleteById()")
    class DeleteTests {

        @Test
        @DisplayName("supprime le client quand il existe")
        void deleteById_supprimeLeClient_quandIlExiste() {
            when(clientRepository.existsById(1L)).thenReturn(true);

            clientService.deleteById(1L);

            verify(clientRepository).deleteById(1L);
        }

        @Test
        @DisplayName("lève ResourceNotFoundException si le client est absent")
        void deleteById_leveException_quandClientAbsent() {
            when(clientRepository.existsById(99L)).thenReturn(false);

            assertThatThrownBy(() -> clientService.deleteById(99L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}

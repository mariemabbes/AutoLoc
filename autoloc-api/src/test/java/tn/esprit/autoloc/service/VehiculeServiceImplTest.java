package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("VehiculeServiceImpl — Tests unitaires")
class VehiculeServiceImplTest {

    @Mock private IVehiculeRepository vehiculeRepository;
    @Mock private IAgenceRepository agenceRepository;
    @Mock private IEquipementRepository equipementRepository;

    @InjectMocks
    private VehiculeServiceImpl vehiculeService;

    private Vehicule vehiculeValide;

    @BeforeEach
    void setUp() {
        vehiculeValide = new Vehicule();
        vehiculeValide.setImmatriculation("100TU1234");
        vehiculeValide.setMarque("Renault");
        vehiculeValide.setModele("Clio");
        vehiculeValide.setCategorie(CategorieVehicule.CITADINE);
        vehiculeValide.setStatut(StatutVehicule.DISPONIBLE);
        vehiculeValide.setTarifJournalier(new BigDecimal("80.00"));
    }

    @Nested
    @DisplayName("check()")
    class CheckTests {

        @Test
        @DisplayName("retourne true pour un véhicule complet")
        void check_retourneTrue_quandVehiculeComplet() {
            assertThat(vehiculeService.check(vehiculeValide, true)).isTrue();
        }

        @Test
        @DisplayName("retourne false si l'immatriculation est vide")
        void check_retourneFalse_quandImmatriculationVide() {
            vehiculeValide.setImmatriculation("");
            assertThat(vehiculeService.check(vehiculeValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false si la catégorie est null")
        void check_retourneFalse_quandCategorieNull() {
            vehiculeValide.setCategorie(null);
            assertThat(vehiculeService.check(vehiculeValide, true)).isFalse();
        }

        @Test
        @DisplayName("retourne false si le tarif journalier est null")
        void check_retourneFalse_quandTarifNull() {
            vehiculeValide.setTarifJournalier(null);
            assertThat(vehiculeService.check(vehiculeValide, true)).isFalse();
        }
    }

    @Test
    @DisplayName("create() persiste le véhicule quand les données sont valides")
    void create_persisteLeVehicule_quandDonneesValides() {
        Vehicule saved = new Vehicule();
        saved.setIdVehicule(1L);
        when(vehiculeRepository.save(any(Vehicule.class))).thenReturn(saved);

        Vehicule result = vehiculeService.create(vehiculeValide);

        assertThat(result.getIdVehicule()).isEqualTo(1L);
        verify(vehiculeRepository).save(vehiculeValide);
    }

    @Test
    @DisplayName("create() lève IllegalArgumentException si l'id est présent")
    void create_leveException_quandIdNonNull() {
        vehiculeValide.setIdVehicule(1L);
        assertThatThrownBy(() -> vehiculeService.create(vehiculeValide))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("findById() retourne le véhicule quand il existe")
    void findById_retourneLeVehicule_quandIlExiste() {
        vehiculeValide.setIdVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehiculeValide));

        assertThat(vehiculeService.findById(1L)).isEqualTo(vehiculeValide);
    }

    @Test
    @DisplayName("findById() lève ResourceNotFoundException si absent")
    void findById_leveException_quandAbsent() {
        when(vehiculeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vehiculeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Nested
    @DisplayName("calculTarif()")
    class CalculTarifTests {

        @Test
        @DisplayName("tarif STANDARD = tarifJournalier × nbJours")
        void calculTarif_standard() {
            // 80 × 5 = 400
            double result = vehiculeService.calculTarif(vehiculeValide, 5, VehiculeOffre.STANDARD);
            assertThat(result).isEqualTo(400.0);
        }

        @Test
        @DisplayName("tarif WEEKEND applique une réduction de 20 %")
        void calculTarif_weekend() {
            // 80 × 0.8 × 2 = 128
            double result = vehiculeService.calculTarif(vehiculeValide, 2, VehiculeOffre.WEEKEND);
            assertThat(result).isEqualTo(128.0);
        }

        @Test
        @DisplayName("tarif LONGUE_DUREE applique une réduction de 25 %")
        void calculTarif_longueDuree_sansSeuilBonus() {
            // 80 × 0.75 × 10 = 600 (< 2000, pas de bonus)
            double result = vehiculeService.calculTarif(vehiculeValide, 10, VehiculeOffre.LONGUE_DUREE);
            assertThat(result).isEqualTo(600.0);
        }

        @Test
        @DisplayName("tarif LONGUE_DUREE > 2000 applique bonus supplémentaire de 5 %")
        void calculTarif_longueDuree_avecSeuilBonus() {
            // tarif = 200 / jour, 75 % de 200 = 150, 150 × 20 = 3000 > 2000 → 3000 × 0.95 = 2850
            vehiculeValide.setTarifJournalier(new BigDecimal("200.00"));
            double result = vehiculeService.calculTarif(vehiculeValide, 20, VehiculeOffre.LONGUE_DUREE);
            assertThat(result).isEqualTo(2850.0);
        }
    }

    @Test
    @DisplayName("desaffecte() met l'agence du véhicule à null")
    void desaffecte_metsAgenceANull() {
        Agence agence = new Agence();
        agence.setIdAgence(1L);
        vehiculeValide.setIdVehicule(1L);
        vehiculeValide.setAgence(agence);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehiculeValide));

        Vehicule result = vehiculeService.desaffecte(1L);

        assertThat(result.getAgence()).isNull();
    }

    @Nested
    @DisplayName("ajouteEquipement()")
    class AjouteEquipementTests {

        @Test
        @DisplayName("ajoute l'équipement au véhicule quand les deux existent")
        void ajouteEquipement_ajouteLEquipement_quandToutExiste() {
            vehiculeValide.setIdVehicule(1L);
            vehiculeValide.setEquipements(new HashSet<>());

            Equipement eq = new Equipement();
            eq.setIdEquipement(10L);
            eq.setLibelle("GPS");

            when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehiculeValide));
            when(equipementRepository.findById(10L)).thenReturn(Optional.of(eq));

            Vehicule result = vehiculeService.ajouteEquipement(1L, 10L);

            assertThat(result.getEquipements()).contains(eq);
        }

        @Test
        @DisplayName("lève ResourceNotFoundException si l'équipement est absent")
        void ajouteEquipement_leveException_quandEquipementAbsent() {
            vehiculeValide.setIdVehicule(1L);
            vehiculeValide.setEquipements(new HashSet<>());
            when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehiculeValide));
            when(equipementRepository.findById(99L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> vehiculeService.ajouteEquipement(1L, 99L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("99");
        }
    }
}

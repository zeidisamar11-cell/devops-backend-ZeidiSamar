
package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    Entreprise entreprise;

    @BeforeEach
    void setUp() {
        entreprise = new Entreprise();
        entreprise.setId(1L);
        entreprise.setNom("NSZ");
        entreprise.setAdresse("Tunis");
    }

    @Test
    void testAddEntreprise() {
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);
        Entreprise result = entrepriseService.addEntreprise(entreprise);
        assertNotNull(result);
        assertEquals("NSZ", result.getNom());
        verify(entrepriseRepository, times(1)).save(entreprise);
    }

    @Test
    void testUpdateEntreprise() {
        entreprise.setNom("NSZ Updated");
        when(entrepriseRepository.save(entreprise)).thenReturn(entreprise);
        Entreprise result = entrepriseService.updateEntreprise(entreprise);
        assertEquals("NSZ Updated", result.getNom());
        verify(entrepriseRepository).save(entreprise);
    }

    @Test
    void testDeleteEntreprise() {
        entrepriseService.deleteEntreprise(1L);
        verify(entrepriseRepository, times(1)).deleteById(1L);
    }

    @Test
    void testGetEntrepriseById_found() {
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(entreprise));
        Entreprise result = entrepriseService.getEntrepriseById(1L);
        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void testGetEntrepriseById_notFound() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(entrepriseService.getEntrepriseById(99L));
    }

    @Test
    void testGetAllEntreprises() {
        Entreprise e2 = new Entreprise();
        e2.setId(2L);
        e2.setNom("ESPRIT");
        when(entrepriseRepository.findAll()).thenReturn(List.of(entreprise, e2));
        List<Entreprise> result = entrepriseService.getAllEntreprises();
        assertEquals(2, result.size());
        verify(entrepriseRepository).findAll();
    }
}

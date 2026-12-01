package tn.esprit.backend.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    Projet projet;

    @BeforeEach
    void setUp() {
        projet = new Projet();
        projet.setId(1L);
        projet.setSujet("Gestion de stock");
    }

    @Test
    void testAddProjet() {
        when(projetRepository.save(projet)).thenReturn(projet);
        Projet result = projetService.addProjet(projet);
        assertEquals("Gestion de stock", result.getSujet());
        verify(projetRepository).save(projet);
    }

    @Test
    void testUpdateProjet() {
        projet.setSujet("Nouveau sujet");
        when(projetRepository.save(projet)).thenReturn(projet);
        assertEquals("Nouveau sujet", projetService.updateProjet(projet).getSujet());
    }

    @Test
    void testDeleteProjet() {
        projetService.deleteProjet(1L);
        verify(projetRepository).deleteById(1L);
    }

    @Test
    void testGetProjetById_found() {
        when(projetRepository.findById(1L)).thenReturn(Optional.of(projet));
        assertEquals(1L, projetService.getProjetById(1L).getId());
    }

    @Test
    void testGetProjetById_notFound() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(projetService.getProjetById(99L));
    }

    @Test
    void testGetAllProjets() {
        when(projetRepository.findAll()).thenReturn(List.of(projet));
        assertEquals(1, projetService.getAllProjets().size());
    }
}

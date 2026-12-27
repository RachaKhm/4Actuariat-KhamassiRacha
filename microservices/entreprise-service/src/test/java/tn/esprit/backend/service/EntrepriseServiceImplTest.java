package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

  @Mock
  EntrepriseRepository repository;

  @InjectMocks
  EntrepriseServiceImpl service;

  @Test
  void getById() {
    Entreprise e = new Entreprise();
    e.setNom("Esprit");
    when(repository.findById(1L)).thenReturn(Optional.of(e));
    assertEquals("Esprit", service.getEntrepriseById(1L).getNom());
  }

  @Test
  void delete() {
    service.deleteEntreprise(1L);
    verify(repository).deleteById(1L);
  }
}

package co.edu.uniajc.agrovalle.service;

import co.edu.uniajc.agrovalle.api.dto.FincaResponse;
import co.edu.uniajc.agrovalle.api.dto.RegistroFincaRequest;
import co.edu.uniajc.agrovalle.domain.Agricultor;
import co.edu.uniajc.agrovalle.domain.Finca;
import co.edu.uniajc.agrovalle.domain.Parcela;
import co.edu.uniajc.agrovalle.repository.AgricultorRepository;
import co.edu.uniajc.agrovalle.repository.FincaRepository;
import co.edu.uniajc.agrovalle.repository.ParcelaRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestiona el registro y la consulta de fincas del agricultor. */
@Service
public class FincaService {
  private final AgricultorRepository agricultorRepository;
  private final FincaRepository fincaRepository;
  private final ParcelaRepository parcelaRepository;

  /** Conecta los perfiles de agricultores con la persistencia de fincas y parcelas. */
  public FincaService(AgricultorRepository agricultorRepository, FincaRepository fincaRepository,
      ParcelaRepository parcelaRepository) {
    this.agricultorRepository = agricultorRepository;
    this.fincaRepository = fincaRepository;
    this.parcelaRepository = parcelaRepository;
  }

  /** Registra la finca del agricultor junto con su parcela inicial de código GENERAL. */
  @Transactional
  public FincaResponse registrar(Long usuarioId, RegistroFincaRequest request) {
    Agricultor agricultor = agricultorRepository.findByUsuario_Id(usuarioId)
        .orElseThrow(() -> new AgricultorNoEncontradoException(usuarioId));
    Finca finca = fincaRepository.save(new Finca(agricultor,
        request.nombre().trim(), request.municipio().trim(), request.direccion().trim()));
    parcelaRepository.save(new Parcela(finca, "GENERAL", agricultor));
    return FincaResponse.from(finca);
  }

  /** Consulta las fincas activas del agricultor ordenadas por nombre. */
  @Transactional(readOnly = true)
  public List<FincaResponse> listar(Long usuarioId) {
    Agricultor agricultor = agricultorRepository.findByUsuario_Id(usuarioId)
        .orElseThrow(() -> new AgricultorNoEncontradoException(usuarioId));
    return fincaRepository.findByAgricultor_IdAndActivaTrueOrderByNombreAsc(agricultor.getId())
        .stream().map(FincaResponse::from).toList();
  }
}

package mx.edu.utez.Recu.service;

import mx.edu.utez.Recu.controller.partida.dto.IniciarPartidaDTO;
import mx.edu.utez.Recu.model.jugador.Jugador;
import mx.edu.utez.Recu.model.jugador.JugadorRepository;
import mx.edu.utez.Recu.model.partida.EstadoPartida;
import mx.edu.utez.Recu.model.partida.Partida;
import mx.edu.utez.Recu.model.partida.PartidaRepository;
import mx.edu.utez.Recu.model.tiro.Tiro;
import mx.edu.utez.Recu.model.tiro.TiroRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Service
public class PartidaService {

    private final JugadorRepository jugadorRepository;
    private final PartidaRepository partidaRepository;
    private final TiroRepository tiroRepository;
    private final Random random = new Random();

    public PartidaService(JugadorRepository jugadorRepository, PartidaRepository partidaRepository, TiroRepository tiroRepository) {
        this.jugadorRepository = jugadorRepository;
        this.partidaRepository = partidaRepository;
        this.tiroRepository = tiroRepository;
    }

    public Partida iniciarPartida(IniciarPartidaDTO dto) {
        Jugador jugador = jugadorRepository.findById(dto.getJugadorId()).orElseThrow(() -> new IllegalArgumentException("Jugador inexistente"));

        if (!jugador.isActivo())
            throw new IllegalArgumentException("El jugador no esta activo");

        if (jugador.getSaldo() < dto.getApuesta())
            throw new IllegalArgumentException("No tienes saldo suficiente");

        jugador.setSaldo(jugador.getSaldo() - dto.getApuesta());
        jugadorRepository.save(jugador);


        Partida partida = new Partida();
        return partidaRepository.save(partida);
    }

    public Tiro realizarTiro(Long partidaId) {
        Partida partida = partidaRepository.findById(partidaId).orElseThrow(() -> new IllegalArgumentException("Partida no encontrada"));

        int dado1 = random.nextInt(6) + 1;
        int dado2 = random.nextInt(6) + 1;
        int suma = dado1 + dado2;


        Tiro tiro = new Tiro();
        tiro.setPartida(partida);
        tiro.setValorDado1(dado1);
        tiro.setValorDado2(dado2);
        tiro.setSuma(suma);

        if (suma == 7 || suma == 11) {
            tiro.setEsGanador(true);
            partida.setEstado(EstadoPartida.FINALIZADA);
            Jugador jugador = partida.getJugador();
            jugador.setSaldo(jugador.getSaldo() + partida.getApuesta() * 2);
            jugadorRepository.save(jugador);
            partidaRepository.save(partida);
        } else if (suma == 2 || suma == 3 || suma == 12) {
            tiro.setEsGanador(false);
            partida.setEstado(EstadoPartida.FINALIZADA);
            partidaRepository.save(partida);
        } else {
            throw new IllegalException("Sigue jugando");
        }
        return tiroRepository.save(tiro);
    }

    public Partida finalizarPartidaManual(Long partidaId) {
        Partida partida = partidaRepository.findById(partidaId).orElseThrow(() -> new IllegalArgumentException("Partida no encontrada"));
        partida.setEstado(EstadoPartida.FINALIZADA)
        return partidaRepository.save(partida);
    }

    public Jugador recargarSaldo(Long jugadorId, double monto) {
        Jugador jugador = jugadorRepository.findById(jugadorId).orElseThrow(() -> new IllegalArgumentException("Jugador no encontrado :c"));
        jugador.setSaldo(jugador.getSaldo() + monto);
        return jugadorRepository.save(jugador);
    }

    public List<Partida> obtenerHistorialPartidas(Long jugadorId) {
        return partidaRepository.findByJugadorId(jugadorId);
    }

}

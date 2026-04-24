package com.example.demo.Service;

import com.example.demo.Models.BeanTicket;
import com.example.demo.Models.BeanUsuario;
import com.example.demo.Models.TicketRepository;
import com.example.demo.Models.UsuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class ProcesoService {
    private TicketRepository ticketRepository;
    private UsuarioRepository usuarioRepository;

    public ProcesoService( TicketRepository ticketRepository, UsuarioRepository usuarioRepository){
        this.ticketRepository = ticketRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public BeanTicket crearTicket(Long idUsuario, String descripcion, String prioridad){

        BeanUsuario usuario = usuarioRepository.findById(idUsuario).get();


        if(!usuario.isActivo()){
            throw new RuntimeException("Usuario Inactivo");
        }

        if(descripcion.isEmpty()){
            throw new RuntimeException("La descripcion no puede estar vacia");
        }

        BeanTicket ticket = new BeanTicket();
        ticket.setDescripcion(descripcion);
        ticket.setEstado("ABIERTO");
        ticket.setPrioridad(prioridad);
        ticket.setUsuario(usuario);

        return ticketRepository.save(ticket);

    }

    public BeanTicket actualizarEstadoTicket(Long ticketId) {
        BeanTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        String estadoActual = ticket.getEstado();

        if (estadoActual.equals("ABIERTO")) {
            ticket.setEstado("EN_PROCESO");
        } else if (estadoActual.equals("EN_PROCESO")) {
            ticket.setEstado("CERRADO");
        } else if (estadoActual.equals("CERRADO")) {
            throw new RuntimeException("No se puede modificar un ticket ya CERRADO");
        }

        return ticketRepository.save(ticket);
    }

    public BeanTicket reasignarPrioridad(Long ticketId, String nuevaPrioridad) {
        BeanTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket no encontrado"));

        if ("CERRADO".equalsIgnoreCase(ticket.getEstado())) {
            throw new RuntimeException("No se puede cambiar la prioridad de un ticket cerrado");
        }

        ticket.setPrioridad(nuevaPrioridad);

        return ticketRepository.save(ticket);
    }

}








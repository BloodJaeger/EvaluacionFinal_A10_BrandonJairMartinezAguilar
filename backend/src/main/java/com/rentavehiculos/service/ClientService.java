package com.rentavehiculos.service;

import com.rentavehiculos.dto.request.ClientRequest;
import com.rentavehiculos.dto.response.ClientResponse;
import com.rentavehiculos.entity.Client;
import com.rentavehiculos.exception.BusinessRuleException;
import com.rentavehiculos.exception.ResourceNotFoundException;
import com.rentavehiculos.repository.ClientRepository;
import com.rentavehiculos.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Gestión de clientes (listado, consulta, alta, edición y baja).
 */
@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final RentalRepository rentalRepository;

    public ClientService(ClientRepository clientRepository, RentalRepository rentalRepository) {
        this.clientRepository = clientRepository;
        this.rentalRepository = rentalRepository;
    }

    /** Lista clientes; si se envía "name" se filtra por coincidencia parcial. */
    @Transactional(readOnly = true)
    public List<ClientResponse> findAll(String name) {
        List<Client> clients = (name == null || name.isBlank())
                ? clientRepository.findAllByOrderByFullNameAsc()
                : clientRepository.findByFullNameContainingIgnoreCaseOrderByFullNameAsc(name.trim());

        return clients.stream().map(ClientResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ClientResponse findById(Long id) {
        return ClientResponse.from(getClient(id));
    }

    @Transactional
    public ClientResponse create(ClientRequest request) {
        Client client = new Client();
        applyChanges(client, request);
        return ClientResponse.from(clientRepository.save(client));
    }

    @Transactional
    public ClientResponse update(Long id, ClientRequest request) {
        Client client = getClient(id);
        applyChanges(client, request);
        return ClientResponse.from(clientRepository.save(client));
    }

    /**
     * Elimina un cliente solo si no tiene rentas registradas (decisión D2:
     * se protege el histórico de rentas con llave foránea ON DELETE RESTRICT).
     */
    @Transactional
    public void delete(Long id) {
        Client client = getClient(id);

        if (rentalRepository.existsByClientId(id)) {
            throw new BusinessRuleException(
                    "No se puede eliminar el cliente porque tiene rentas registradas en el histórico");
        }

        clientRepository.delete(client);
    }

    private Client getClient(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró el cliente con id " + id));
    }

    private void applyChanges(Client client, ClientRequest request) {
        client.setFullName(request.fullName().trim());
        client.setAddress(request.address().trim());
        client.setBirthDate(request.birthDate());
        client.setPhone(request.phone().trim());
    }
}

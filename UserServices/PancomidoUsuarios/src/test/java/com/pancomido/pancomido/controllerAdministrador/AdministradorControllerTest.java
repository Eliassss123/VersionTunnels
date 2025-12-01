package com.pancomido.pancomido.controllerAdministrador;

import com.pancomido.administrador.ProductoDTOAdmin.productoDTOAdmin;
import com.pancomido.administrador.controllerAdministrador.AdministradorController;
import com.pancomido.administrador.modelAdministrador.Administrador;
import com.pancomido.administrador.serviceAdministrador.AdminService;
import com.pancomido.cliente.modelCliente.Cliente;
import com.pancomido.cliente.serviceCliente.ClienteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class AdministradorControllerTest {

    @InjectMocks
    private AdministradorController adminController;

    @Mock
    private AdminService adminService;

    @Mock
    private ClienteService clienteService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testCrearAdministrador() {
        Administrador admin = new Administrador();
        admin.setNombre("Pedro");

        when(adminService.crearAdmin(admin)).thenReturn(admin);

        Administrador creado = adminController.crear(admin);

        assertThat(creado.getNombre()).isEqualTo("Pedro");
        verify(adminService).crearAdmin(admin);
    }

    @Test
    void testListarAdministradores() {
        List<Administrador> lista = List.of(new Administrador(), new Administrador());
        when(adminService.listarAdmins()).thenReturn(lista);

        List<Administrador> resultado = adminController.listar();

        assertThat(resultado).hasSize(2);
        verify(adminService).listarAdmins();
    }

    @Test
    void testObtenerProductosPorIds() {
        List<Long> ids = List.of(1L, 2L);
        List<productoDTOAdmin> productos = List.of(
                new productoDTOAdmin(1L, "Pan", 1000.0),
                new productoDTOAdmin(2L, "Kuchen", 2000.0)
        );

        when(adminService.obtenerProductosPorIds(ids)).thenReturn(productos);

        ResponseEntity<List<productoDTOAdmin>> response = adminController.obtenerProductos(ids);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).hasSize(2);
        verify(adminService).obtenerProductosPorIds(ids);
    }

    @Test
    void testCrearClienteYUsuario_conClienteValido() {
        Cliente cliente = new Cliente();

        ResponseEntity<String> response = adminController.crearClienteYUsuario(cliente);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Cliente y usuario creados correctamente");
        verify(clienteService).crearCliente(cliente);
    }

    @Test
    void testCrearClienteYUsuario_conError() {
        Cliente cliente = new Cliente();
        doThrow(new RuntimeException("Error inesperado"))
                .when(clienteService).crearCliente(cliente);

        ResponseEntity<String> response = adminController.crearClienteYUsuario(cliente);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).contains("Error al crear cliente y usuario");
    }

    @Test
    void testEliminarCliente_exitoso() {
        ResponseEntity<String> response = adminController.eliminarCliente("12345678-9");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Cliente eliminado con RUN 12345678-9");
        verify(adminService).eliminarCliente("12345678-9");
    }

    @Test
    void testEliminarCliente_noEncontrado() {
        doThrow(new RuntimeException("No existe"))
                .when(adminService).eliminarCliente("99999999-9");

        ResponseEntity<String> response = adminController.eliminarCliente("99999999-9");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("No existe");
    }

    @Test
    void testBuscarCliente_encontrado() {
        Cliente cliente = new Cliente();
        cliente.setRun("12345678-9");
        when(adminService.buscarCliente("12345678-9"))
                .thenReturn(Optional.of(cliente));

        ResponseEntity<Cliente> response = adminController.buscarCliente("12345678-9");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getRun()).isEqualTo("12345678-9");
    }

    @Test
    void testBuscarCliente_noEncontrado() {
        when(adminService.buscarCliente("00000000-0")).thenReturn(Optional.empty());

        ResponseEntity<Cliente> response = adminController.buscarCliente("00000000-0");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }
}

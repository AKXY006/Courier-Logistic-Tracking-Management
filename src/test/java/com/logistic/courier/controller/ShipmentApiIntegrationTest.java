package com.logistic.courier.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.courier.entity.Customer;
import com.logistic.courier.entity.DeliveryAgent;
import com.logistic.courier.entity.Warehouse;
import com.logistic.courier.repository.CustomerRepository;
import com.logistic.courier.repository.DeliveryAgentRepository;
import com.logistic.courier.repository.ParcelRepository;
import com.logistic.courier.repository.PaymentRepository;
import com.logistic.courier.repository.ShipmentRepository;
import com.logistic.courier.repository.TrackingHistoryRepository;
import com.logistic.courier.repository.WarehouseRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ShipmentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private WarehouseRepository warehouseRepository;

    @Autowired
    private DeliveryAgentRepository deliveryAgentRepository;

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private ParcelRepository parcelRepository;

    @Autowired
    private TrackingHistoryRepository trackingHistoryRepository;

    @Test
    void createsShipmentWithServerSidePriceAndCascadesDelete() throws Exception {
        Customer customer = persistCustomer();
        Warehouse warehouse = persistWarehouse();
        DeliveryAgent agent = persistAgent();

        String payload = """
                {
                  "trackingNumber": "TRK-100001",
                  "source": "Bengaluru",
                  "destination": "Mumbai",
                  "deliveryDate": "%s",
                  "customer": { "customerId": %d },
                  "warehouse": { "warehouseId": %d },
                  "deliveryAgent": { "deliveryId": %d },
                  "payment": { "paymentType": "UPI" },
                  "parcel": { "parcelType": "ELECTRONICS", "fragile": false, "weight": 3 }
                }
                """.formatted(
                        LocalDate.now().plusDays(3),
                        customer.getCustomerId(),
                        warehouse.getWarehouseId(),
                        agent.getDeliveryId());

        mockMvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.payment.amount").value(200.00))
                .andExpect(jsonPath("$.data.payment.paymentStatus").value("PENDING"))
                .andExpect(jsonPath("$.data.payment.paymentDateTime").exists())
                .andExpect(jsonPath("$.data.shipmentDateTime").exists())
                .andExpect(jsonPath("$.data.parcel.parcelType").value("ELECTRONICS"))
                .andExpect(jsonPath("$.data.parcel.weight").value(3))
                .andExpect(jsonPath("$.data.trackingNumber").value("TRK-100001"));

        Integer shipmentId = shipmentRepository.findAll().getFirst().getShipmentId();

        mockMvc.perform(patch("/api/shipments/{id}/status", shipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"PICKED_UP\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PICKED_UP"));

        mockMvc.perform(patch("/api/shipments/{id}/status", shipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Cannot change shipment status from PICKED_UP to DELIVERED."));

        mockMvc.perform(post("/api/shipments/{id}/tracking-history", shipmentId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "location": "Bengaluru hub",
                                  "remarks": "Parcel picked up by courier",
                                  "trackingStatus": "PICKED_UP"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.trackingStatus").value("PICKED_UP"));

        // A customer that still has shipments must not be deletable.
        mockMvc.perform(delete("/api/customers/{id}", customer.getCustomerId()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Customer cannot be deleted because shipments are assigned to it."));

        mockMvc.perform(delete("/api/shipments/{id}", shipmentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusCode").value(200));

        assertThat(shipmentRepository.count()).isZero();
        assertThat(paymentRepository.count()).isZero();
        assertThat(parcelRepository.count()).isZero();
        assertThat(trackingHistoryRepository.count()).isZero();
    }

    @Test
    void rejectsShipmentForUnavailableAgent() throws Exception {
        Customer customer = persistCustomer();
        Warehouse warehouse = persistWarehouse();
        DeliveryAgent agent = persistAgent();
        agent.setAvailable(false);
        deliveryAgentRepository.saveAndFlush(agent);

        String payload = """
                {
                  "trackingNumber": "TRK-100002",
                  "source": "Bengaluru",
                  "destination": "Mumbai",
                  "deliveryDate": "%s",
                  "customer": { "customerId": %d },
                  "warehouse": { "warehouseId": %d },
                  "deliveryAgent": { "deliveryId": %d },
                  "payment": { "paymentType": "CASH" },
                  "parcel": { "parcelType": "DOCUMENT", "fragile": false, "weight": 3 }
                }
                """.formatted(
                        LocalDate.now().plusDays(3),
                        customer.getCustomerId(),
                        warehouse.getWarehouseId(),
                        agent.getDeliveryId());

        mockMvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.statusCode").value(409))
                .andExpect(jsonPath("$.message").value("Delivery agent is not available."));
    }

    private Customer persistCustomer() {
        Customer customer = new Customer();
        customer.setCustomerName("Asha Rao");
        customer.setCustomerEmail("asha@example.com");
        customer.setCustomerPhoneNumber("9876543210");
        customer.setCustomerAddress("12 MG Road, Bengaluru");
        return customerRepository.saveAndFlush(customer);
    }

    private Warehouse persistWarehouse() {
        Warehouse warehouse = new Warehouse();
        warehouse.setWarehouseName("Bengaluru Central");
        warehouse.setWarehouseLocation("Bengaluru");
        warehouse.setCapacity(500);
        warehouse.setWarehousePhoneNumber("0801234567");
        return warehouseRepository.saveAndFlush(warehouse);
    }

    private DeliveryAgent persistAgent() {
        DeliveryAgent agent = new DeliveryAgent();
        agent.setName("Ravi Kumar");
        agent.setPhoneNumber("9123456780");
        agent.setVehicleNumber("KA01AB1234");
        agent.setAvailable(true);
        agent.setRating(new BigDecimal("4.50"));
        return deliveryAgentRepository.saveAndFlush(agent);
    }
}

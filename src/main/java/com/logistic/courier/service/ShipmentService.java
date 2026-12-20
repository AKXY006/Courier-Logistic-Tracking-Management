package com.logistic.courier.service;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.logistic.courier.entity.Customer;
import com.logistic.courier.entity.DeliveryAgent;
import com.logistic.courier.entity.Parcel;
import com.logistic.courier.entity.Payment;
import com.logistic.courier.entity.PaymentStatus;
import com.logistic.courier.entity.Shipment;
import com.logistic.courier.entity.ShipmentStatus;
import com.logistic.courier.entity.TrackingHistory;
import com.logistic.courier.entity.TrackingStatus;
import com.logistic.courier.entity.Warehouse;
import com.logistic.courier.exception.AgentUnavailableException;
import com.logistic.courier.exception.DuplicateResourceException;
import com.logistic.courier.exception.InvalidInputException;
import com.logistic.courier.exception.InvalidStatusException;
import com.logistic.courier.exception.ResourceInUseException;
import com.logistic.courier.exception.ResourceNotFoundException;
import com.logistic.courier.exception.WarehouseCapacityExceededException;
import com.logistic.courier.repository.CustomerRepository;
import com.logistic.courier.repository.DeliveryAgentRepository;
import com.logistic.courier.repository.ShipmentRepository;
import com.logistic.courier.repository.WarehouseRepository;
import com.logistic.courier.util.ResponseStructure;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private static final List<ShipmentStatus> ACTIVE_STATUSES = List.of(
            ShipmentStatus.PENDING,
            ShipmentStatus.PICKED_UP,
            ShipmentStatus.IN_TRANSIT,
            ShipmentStatus.OUT_FOR_DELIVERY);

    private final ShipmentRepository shipmentRepository;
    private final CustomerRepository customerRepository;
    private final WarehouseRepository warehouseRepository;
    private final DeliveryAgentRepository deliveryAgentRepository;
    private final PricingService pricingService;

    /**
     * The client sends the shipment as a JSON object with nested
     * customer / warehouse / deliveryAgent objects that contain only their ids.
     * Payment, parcel and the first tracking event are completed on the server.
     */
    @Transactional
    public ResponseEntity<ResponseStructure<Shipment>> create(Shipment request) {
        if (shipmentRepository.existsByTrackingNumber(request.getTrackingNumber())) {
            throw new DuplicateResourceException("Tracking number already exists.");
        }
        if (request.getDeliveryDate() == null) {
            throw new InvalidInputException("Delivery date is required.");
        }
        if (request.getDeliveryDate().isBefore(LocalDate.now())) {
            throw new InvalidInputException("Delivery date must be today or later.");
        }
        if (request.getCustomer() == null || request.getCustomer().getCustomerId() == null) {
            throw new InvalidInputException("Customer id is required.");
        }
        if (request.getWarehouse() == null || request.getWarehouse().getWarehouseId() == null) {
            throw new InvalidInputException("Warehouse id is required.");
        }
        if (request.getDeliveryAgent() == null
                || request.getDeliveryAgent().getDeliveryId() == null) {
            throw new InvalidInputException("Delivery agent id is required.");
        }
        if (request.getPayment() == null) {
            throw new InvalidInputException("Payment details are required.");
        }
        if (request.getParcel() == null) {
            throw new InvalidInputException("Parcel details are required.");
        }

        Customer customer = getCustomer(request.getCustomer().getCustomerId());
        Warehouse warehouse = getWarehouse(request.getWarehouse().getWarehouseId());
        DeliveryAgent agent = getAgent(request.getDeliveryAgent().getDeliveryId());

        if (!Boolean.TRUE.equals(agent.getAvailable())) {
            throw new AgentUnavailableException("Delivery agent is not available.");
        }
        ensureWarehouseHasCapacity(warehouse);

        Payment payment = request.getPayment();
        payment.setPaymentId(null);
        payment.setPaymentStatus(PaymentStatus.PENDING);
        payment.setAmount(pricingService.calculateShippingCost(
                request.getParcel().getWeight(),
                Boolean.TRUE.equals(request.getParcel().getFragile())));

        Parcel parcel = request.getParcel();
        parcel.setParcelId(null);

        // The server owns these values, never the client.
        request.setShipmentId(null);
        request.setStatus(ShipmentStatus.PENDING);
        request.setCustomer(customer);
        request.setWarehouse(warehouse);
        request.setDeliveryAgent(agent);

        // An agent can only work on one active shipment at a time.
        agent.setAvailable(false);

        payment.setShipment(request);
        parcel.setShipment(request);

        // The create flow records the first tracking event automatically.
        TrackingHistory initialEvent = new TrackingHistory();
        initialEvent.setLocation(request.getSource());
        initialEvent.setRemarks("Shipment created.");
        initialEvent.setTrackingStatus(TrackingStatus.SHIPMENT_CREATED);
        request.addTrackingHistory(initialEvent);

        Shipment saved = shipmentRepository.saveAndFlush(request);
        return ResponseEntity
                .created(URI.create("/api/shipments/" + saved.getShipmentId()))
                .body(new ResponseStructure<>(HttpStatus.CREATED.value(),
                        "Shipment created successfully.", saved));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Shipment>>> findAll() {
        return ok("Shipments retrieved successfully.", shipmentRepository.findAll());
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<Shipment>> findById(Integer shipmentId) {
        return ok("Shipment retrieved successfully.", getShipment(shipmentId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<Shipment>> findByTrackingNumber(String trackingNumber) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with tracking number: " + trackingNumber));
        return ok("Shipment retrieved successfully.", shipment);
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByCustomer(Integer customerId) {
        getCustomer(customerId);
        return ok("Shipments retrieved successfully.",
                shipmentRepository.findByCustomerCustomerId(customerId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByWarehouse(Integer warehouseId) {
        getWarehouse(warehouseId);
        return ok("Shipments retrieved successfully.",
                shipmentRepository.findByWarehouseWarehouseId(warehouseId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByDeliveryAgent(
            Integer deliveryAgentId) {

        getAgent(deliveryAgentId);
        return ok("Shipments retrieved successfully.",
                shipmentRepository.findByDeliveryAgentDeliveryId(deliveryAgentId));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByStatus(ShipmentStatus status) {
        return ok("Shipments retrieved successfully.", shipmentRepository.findByStatus(status));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByRoute(
            String source, String destination) {

        return ok("Shipments retrieved successfully.",
                shipmentRepository.findBySourceIgnoreCaseAndDestinationIgnoreCase(
                        source, destination));
    }

    @Transactional(readOnly = true)
    public ResponseEntity<ResponseStructure<List<Shipment>>> findByDeliveryDate(
            LocalDate deliveryDate) {

        return ok("Shipments retrieved successfully.",
                shipmentRepository.findByDeliveryDate(deliveryDate));
    }

    @Transactional
    public ResponseEntity<ResponseStructure<Shipment>> updateStatus(
            Integer shipmentId, ShipmentStatus target) {

        if (target == null) {
            throw new InvalidInputException("Shipment status is required.");
        }

        Shipment shipment = getShipment(shipmentId);
        ShipmentStatus current = shipment.getStatus();

        if (current == target) {
            throw new InvalidStatusException(
                    "Shipment is already in " + target + " status.");
        }
        if (!current.canTransitionTo(target)) {
            throw new InvalidStatusException(
                    "Cannot change shipment status from " + current + " to " + target + ".");
        }

        if (target == ShipmentStatus.DELIVERED) {
            ensurePaymentSettled(shipment);
        }
        if (target == ShipmentStatus.CANCELLED) {
            refundPaymentIfNeeded(shipment);
        }

        shipment.setStatus(target);
        addStatusTrackingEvent(shipment, target);
        releaseAgentIfTerminal(shipment, target);

        Shipment updated = shipmentRepository.saveAndFlush(shipment);
        return ok("Shipment status updated successfully.", updated);
    }

    @Transactional
    public ResponseEntity<ResponseStructure<Shipment>> assignDeliveryAgent(
            Integer shipmentId, Integer deliveryAgentId) {

        if (deliveryAgentId == null) {
            throw new InvalidInputException("Delivery agent id is required.");
        }

        Shipment shipment = getShipment(shipmentId);
        ensureShipmentIsActive(shipment);

        DeliveryAgent agent = getAgent(deliveryAgentId);
        if (shipment.getDeliveryAgent().getDeliveryId().equals(agent.getDeliveryId())) {
            throw new InvalidStatusException("Delivery agent is already assigned to this shipment.");
        }
        if (!Boolean.TRUE.equals(agent.getAvailable())) {
            throw new AgentUnavailableException("Delivery agent is not available.");
        }

        DeliveryAgent previousAgent = shipment.getDeliveryAgent();
        previousAgent.setAvailable(true);
        agent.setAvailable(false);

        shipment.setDeliveryAgent(agent);
        Shipment updated = shipmentRepository.saveAndFlush(shipment);
        return ok("Delivery agent assigned successfully.", updated);
    }

    @Transactional
    public ResponseEntity<ResponseStructure<Shipment>> assignWarehouse(
            Integer shipmentId, Integer warehouseId) {

        if (warehouseId == null) {
            throw new InvalidInputException("Warehouse id is required.");
        }

        Shipment shipment = getShipment(shipmentId);
        ensureShipmentIsActive(shipment);

        Warehouse warehouse = getWarehouse(warehouseId);
        if (shipment.getWarehouse().getWarehouseId().equals(warehouse.getWarehouseId())) {
            throw new InvalidStatusException("Warehouse is already assigned to this shipment.");
        }
        ensureWarehouseHasCapacity(warehouse);

        shipment.setWarehouse(warehouse);
        Shipment updated = shipmentRepository.saveAndFlush(shipment);
        return ok("Warehouse assigned successfully.", updated);
    }

    @Transactional
    public ResponseEntity<ResponseStructure<String>> delete(Integer shipmentId) {
        Shipment shipment = getShipment(shipmentId);
        if (shipment.getStatus() == ShipmentStatus.DELIVERED) {
            throw new ResourceInUseException(
                    "Delivered shipment cannot be deleted because it is kept for audit records.");
        }
        releaseAgent(shipment);
        // Force the lazy collection to load so cascade removal also deletes
        // tracking events that were created in a previous transaction.
        shipment.getTrackingHistory().size();
        shipmentRepository.delete(shipment);
        return ok("Shipment deleted successfully.", "Shipment deleted successfully");
    }

    private void ensureShipmentIsActive(Shipment shipment) {
        if (shipment.getStatus() == ShipmentStatus.DELIVERED
                || shipment.getStatus() == ShipmentStatus.CANCELLED) {
            throw new InvalidStatusException(
                    "Shipment cannot be modified because it is already " + shipment.getStatus() + ".");
        }
    }

    private void ensureWarehouseHasCapacity(Warehouse warehouse) {
        long activeShipments = shipmentRepository.countByWarehouseWarehouseIdAndStatusIn(
                warehouse.getWarehouseId(), ACTIVE_STATUSES);
        if (activeShipments >= warehouse.getCapacity()) {
            throw new WarehouseCapacityExceededException(
                    "Warehouse capacity is full for warehouse id: " + warehouse.getWarehouseId());
        }
    }

    private void ensurePaymentSettled(Shipment shipment) {
        Payment payment = shipment.getPayment();
        if (payment == null || payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new InvalidStatusException(
                    "Shipment cannot be marked DELIVERED until payment status is SUCCESS.");
        }
    }

    private void refundPaymentIfNeeded(Shipment shipment) {
        Payment payment = shipment.getPayment();
        if (payment != null && payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
            payment.setPaymentStatus(PaymentStatus.REFUNDED);
        }
    }

    private void addStatusTrackingEvent(Shipment shipment, ShipmentStatus target) {
        TrackingHistory event = new TrackingHistory();
        event.setLocation(resolveTrackingLocation(shipment, target));
        event.setRemarks("Shipment status updated to " + target + ".");
        event.setTrackingStatus(toTrackingStatus(target));
        shipment.addTrackingHistory(event);
    }

    private TrackingStatus toTrackingStatus(ShipmentStatus status) {
        return switch (status) {
            case PICKED_UP -> TrackingStatus.PICKED_UP;
            case IN_TRANSIT -> TrackingStatus.IN_TRANSIT;
            case OUT_FOR_DELIVERY -> TrackingStatus.OUT_FOR_DELIVERY;
            case DELIVERED -> TrackingStatus.DELIVERED;
            case CANCELLED -> TrackingStatus.CANCELLED;
            default -> throw new InvalidStatusException(
                    "No tracking event mapping for shipment status: " + status);
        };
    }

    private String resolveTrackingLocation(Shipment shipment, ShipmentStatus target) {
        if (target == ShipmentStatus.OUT_FOR_DELIVERY
                || target == ShipmentStatus.DELIVERED) {
            return shipment.getDestination();
        }
        return shipment.getWarehouse().getWarehouseLocation();
    }

    private void releaseAgentIfTerminal(Shipment shipment, ShipmentStatus target) {
        if (target == ShipmentStatus.DELIVERED || target == ShipmentStatus.CANCELLED) {
            releaseAgent(shipment);
        }
    }

    private void releaseAgent(Shipment shipment) {
        DeliveryAgent agent = shipment.getDeliveryAgent();
        if (agent != null) {
            agent.setAvailable(true);
        }
    }

    private Shipment getShipment(Integer shipmentId) {
        return shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Shipment not found with id: " + shipmentId));
    }

    private Customer getCustomer(Integer customerId) {
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Customer not found with id: " + customerId));
    }

    private Warehouse getWarehouse(Integer warehouseId) {
        return warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Warehouse not found with id: " + warehouseId));
    }

    private DeliveryAgent getAgent(Integer deliveryAgentId) {
        return deliveryAgentRepository.findById(deliveryAgentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Delivery agent not found with id: " + deliveryAgentId));
    }

    private <T> ResponseEntity<ResponseStructure<T>> ok(String message, T data) {
        return ResponseEntity.ok(new ResponseStructure<>(HttpStatus.OK.value(), message, data));
    }
}

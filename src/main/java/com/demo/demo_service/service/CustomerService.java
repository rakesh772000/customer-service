package com.demo.demo_service.service;

import com.demo.demo_service.dto.CustomerDetails;
import com.demo.demo_service.entity.Address;
import com.demo.demo_service.entity.Customer;
import com.demo.demo_service.exception.CustomerNotFoundException;
import com.demo.demo_service.exception.EmailAlreadyExistsException;
import com.demo.demo_service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private static final Logger logger = Logger.getLogger(CustomerService.class.getName());

    private final CustomerRepository repository;

    public Customer createCustomer(Customer customer){
        logger.info("new customer into out store with name "+customer.getName());
        Optional<Customer> byEmail = repository.findByEmail(customer.getEmail());
        if(byEmail.isPresent()){
            logger.info("already customer found with  "+customer.getName());
            throw new EmailAlreadyExistsException("Email already exist, you cant create new account");
        }
        if(customer.getAddress()!=null){
            System.out.println(customer.getAddress());
           for (Address address:customer.getAddress()){
               System.out.println(address);
               address.setCustomer(customer);
               System.out.println(address);
           }
        }
        logger.info("successfully added new customer with id "+customer.getId());
        return repository.save(customer);
    }

    public List<CustomerDetails> getAllCustomers(){
        logger.info("Fetching all customers");
       List<Customer> list =repository.findAll().stream().toList();
       CustomerDetails customerDetails=new CustomerDetails();

//       list.stream().flatMap(e->{
//           customerDetails.setName(e.getName());
//           customerDetails.setEmail(e.getEmail());
//           customerDetails.setPhone(e.getPhone());
//           customerDetails.setVillage(e.getAddress());
//       })
        List<CustomerDetails> detailsList = list.stream()
                .flatMap(customer -> customer.getAddress().stream()
                        .map(address -> new CustomerDetails(
                                customer.getName(),
                                customer.getPhone(),
                                customer.getEmail(),
                                address.getVillage(),
                                address.getDistict(),
                                address.getState()
                        ))
                )
                .toList();
        logger.info("Successfully fetched all customers data");
        return detailsList;
    }

    public void deleteCustomer(Long id){
        logger.info("you trying to delete customer data");
        Customer cust = repository.findById(id).orElseThrow(() -> new CustomerNotFoundException("Customer not found with " + id ));
        if(cust!=null) {
            repository.deleteById(id);
            logger.info("successfully deleted customer data with id "+ id);
        }
    }
}


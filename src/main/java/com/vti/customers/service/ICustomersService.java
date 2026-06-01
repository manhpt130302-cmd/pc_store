package com.vti.customers.service;

import com.vti.customers.dto.CustomersRequest;
import com.vti.customers.dto.CustomersResponse;

public interface ICustomersService {

	CustomersResponse showInForCustomer(String email);

	CustomersResponse updateInfor(String email, CustomersRequest request);

	CustomersResponse lookAccount(String email);

}

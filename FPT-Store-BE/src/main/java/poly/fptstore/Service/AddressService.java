package poly.fptstore.Service;

import poly.fptstore.Entity.Address;
import java.util.List;

public interface AddressService {
    List<Address> getMyAddresses(String username);
    void addAddress(String username, Address address);
    void updateAddress(String username, String addressId, Address address);
    void deleteAddress(String username, String addressId);
}
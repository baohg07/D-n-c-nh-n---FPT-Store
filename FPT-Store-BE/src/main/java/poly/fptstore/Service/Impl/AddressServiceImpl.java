package poly.fptstore.Service.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import poly.fptstore.Entity.Address;
import poly.fptstore.Repository.FireBaseAddressRepository;
import poly.fptstore.Service.AddressService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final FireBaseAddressRepository addressRepo;

    @Override
    public List<Address> getMyAddresses(String username) {
        return addressRepo.getList(username);
    }

    @Override
    public void addAddress(String username, Address address) {
        // Có thể thêm validate dữ liệu ở đây (VD: sđt phải đủ 10 số...)
        addressRepo.save(username, address);
    }

    @Override
    public void updateAddress(String username, String addressId, Address address) {
        addressRepo.update(username, addressId, address);
    }

    @Override
    public void deleteAddress(String username, String addressId) {
        addressRepo.delete(username, addressId);
    }
}
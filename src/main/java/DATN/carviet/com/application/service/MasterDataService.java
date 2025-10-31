package DATN.carviet.com.application.service;

import DATN.carviet.com.application.command.response.SelectBrandResponse;
import codec.common.Response;

import java.util.List;

public interface MasterDataService {
    Response<List<SelectBrandResponse>> selectBrands(String dealerId);

}

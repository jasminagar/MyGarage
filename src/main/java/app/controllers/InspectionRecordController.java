package app.controllers;

import app.dao.CarDao;
import app.dao.InspectionRecordDao;
import app.entities.Car;
import app.entities.InspectionRecord;
import app.entities.User;
import io.javalin.apibuilder.EndpointGroup;
import io.javalin.http.Context;
import app.security.EnumRoles;
import app.services.VehicleService;
import jakarta.persistence.NoResultException;

import java.util.List;

import static io.javalin.apibuilder.ApiBuilder.delete;
import static io.javalin.apibuilder.ApiBuilder.get;

public class InspectionRecordController {

    private final InspectionRecordDao serviceRecordDao;
    private final VehicleService importVehicleService;
    private final CarDao carDao;

    public InspectionRecordController(InspectionRecordDao serviceRecordDao, VehicleService importVehicleService, CarDao carDao) {
        this.serviceRecordDao = serviceRecordDao;
        this.importVehicleService = importVehicleService;
        this.carDao = carDao;
    }

    public EndpointGroup getRoutes() {
        return () -> {
            get("/service-records", ctx -> getAllServiceRecords(ctx), EnumRoles.ADMIN);
            get("/service-records/service-records/{username}", ctx -> getAllRecordsForUser(ctx), EnumRoles.USER, EnumRoles.ADMIN);
            get("/service-records/{id}", ctx -> getServiceRecordById(ctx), EnumRoles.USER, EnumRoles.ADMIN);
            get("/service-records/car/{carId}", ctx -> getServiceRecordsByCarId(ctx), EnumRoles.USER, EnumRoles.ADMIN);
            get("/service-records/car/{carId}/latest", ctx -> getServiceRecordsByCarIdOrderByDate(ctx), EnumRoles.USER, EnumRoles.ADMIN);
            delete("/service-records/delete/{id}", ctx -> deleteServiceRecord(ctx), EnumRoles.USER, EnumRoles.ADMIN);
        };
    }

    private void getAllRecordsForUser(Context context) {
        try {
            String username = context.pathParam("username");

            User user = carDao.findUserByUsername(username);

            List<InspectionRecord> allRecors = serviceRecordDao.findRecordsByUserId(user.getId());

            context.status(200);
            context.json(allRecors);

        } catch (NoResultException e) {
            context.status(404);
            context.json("User not found");

        } catch (Exception e) {
            context.status(500);
            context.json("Could not retrieve records for user");
        }
    }

    private void getAllServiceRecords(Context context) {
        List<InspectionRecord> serviceRecords =
                serviceRecordDao.findAllServiceRecords();

        context.json(serviceRecords);
    }

    private void getServiceRecordById(Context context) {
        Integer id = Integer.parseInt(context.pathParam("id"));

        InspectionRecord serviceRecord =
                serviceRecordDao.findServiceRecordById(id);

        if (serviceRecord == null) {
            context.status(404);
            context.result("Service record not found");
            return;
        }

        context.json(serviceRecord);
    }

    private void getServiceRecordsByCarId(Context context) {
        Integer carId = Integer.parseInt(context.pathParam("carId"));

        List<InspectionRecord> serviceRecords =
                serviceRecordDao.findServiceRecordByCarId(carId);

        context.json(serviceRecords);
    }

    private void getServiceRecordsByCarIdOrderByDate(Context context) {
        Integer carId = Integer.parseInt(context.pathParam("carId"));

        List<InspectionRecord> serviceRecords =
                serviceRecordDao.findServiceRecordByCarIdOrderByDateDesc(carId);

        context.json(serviceRecords);
    }

    private void deleteServiceRecord(Context context) {
        Integer id = Integer.parseInt(context.pathParam("id"));

        InspectionRecord serviceRecord =
                serviceRecordDao.findServiceRecordById(id);

        if (serviceRecord == null) {
            context.status(404);
            context.result("Service record not found");
            return;
        }

        serviceRecordDao.deleteServiceRecord(id);

        context.status(204);
    }
}
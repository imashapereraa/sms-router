package com.lemonteastudio.sms_router.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CarrierRoutingServiceTest {

    private CarrierRoutingService carrierRoutingService;

    @BeforeEach
    void setUp() {
        // fresh instance before each test so the AU counter resets
        carrierRoutingService = new CarrierRoutingService();
    }

    /*
        AU routing tests
        Checks that AU numbers alternate between Telstra and Optus
    */

    @Test
    void firstAuCall_shouldRoutToTelstra() {
        assertEquals("Telstra", carrierRoutingService.route("+61491570156"));
    }

    @Test
    void secondAuCall_shouldRouteToOptus() {
        carrierRoutingService.route("+61491570156");
        assertEquals("Optus", carrierRoutingService.route("+61491570156"));
    }

    @Test
    void thirdAuCall_shouldRouteBackToTelstra() {
        // verifies the counter wraps back around correctly
        carrierRoutingService.route("+61491570156");
        carrierRoutingService.route("+61491570156");
        assertEquals("Telstra", carrierRoutingService.route("+61491570156"));
    }

    /*
        NZ routing tests
    */

    @Test
    void nzNumber_shouldRouteToSpark() {
        assertEquals("Spark", carrierRoutingService.route("+6421234567"));
    }

    @Test
    void nzNumber_shouldAlwaysRouteToSpark() {
        // NZ never alternates — always Spark regardless of call count
        carrierRoutingService.route("+6421234567");
        carrierRoutingService.route("+6421234567");
        assertEquals("Spark", carrierRoutingService.route("+6421234567"));
    }

    /*
        Other routing tests
    */

    @Test
    void usNumber_shouldRouteToGlobal() {
        assertEquals("Global", carrierRoutingService.route("+12025550123"));
    }

    @Test
    void ukNumber_shouldRouteToGlobal() {
        assertEquals("Global", carrierRoutingService.route("+447911123456"));
    }

    /*
        AU counter overflow test
        Verifies the counter never overflows by cycling correctly at high call counts
    */

    @Test
    void auCounter_shouldNotOverflowAfterManyCalls() {
        // run 1000 AU calls — if the counter overflowed the alternation would break
        for (int i = 0; i < 1000; i++) {
            carrierRoutingService.route("+61491570156");
        }
        // after 1000 calls (even) counter resets to 0 — next call should be Telstra
        assertEquals("Telstra", carrierRoutingService.route("+61491570156"));
        // and the one after that should be Optus — proving alternation still works
        assertEquals("Optus", carrierRoutingService.route("+61491570156"));
    }
}

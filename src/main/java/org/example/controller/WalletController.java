package org.example.controller;

import org.example.dto.SpendRequest;
import org.example.dto.TransferRequest;
import org.example.entity.Wallet;
import org.example.service.WalletService;
import org.example.dto.TopUpRequest;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    @Autowired
    private WalletService walletService;


    @PostMapping
    public Wallet createWallet(@RequestParam String owner) {
        return walletService.createWallet(owner);
    }

    @GetMapping("/{id}")
    public Wallet getWallet(@PathVariable Long id) {
        return walletService.getWallet(id);
    }

    @PostMapping("/{id}/spend")
    public Wallet spend(@PathVariable Long id,
                        @RequestBody @Valid SpendRequest request) {
        return walletService.spend(id, request.getAmount());
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody @Valid TransferRequest request) {
        return walletService.transfer(request);
    }

    @PostMapping("/{id}/topup")
    public Wallet topUp(@PathVariable Long id,
                        @RequestBody @Valid TopUpRequest request) {
        return walletService.topUp(id, request.getAmount());
    }
}
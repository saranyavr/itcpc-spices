package com.itcpc.spices.payment.controller;
import com.itcpc.spices.payment.service.*; import com.itcpc.spices.payment.dto.*; import com.itcpc.spices.common.dto.ApiResponse;
import jakarta.validation.Valid; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.util.Map;
@RestController @RequestMapping("/api/payment")
public class PaymentController {
 private final PaymentService service; private final RazorpayClient razorpay;
 public PaymentController(PaymentService s,RazorpayClient r){service=s;razorpay=r;}
 @PostMapping("/orders/{billId}") public ApiResponse<CreateOrderResponse> create(@PathVariable Long billId,Authentication auth){return ApiResponse.ok(service.createOrder(billId,auth.getName()));}
 @PostMapping("/verify") public ApiResponse<Map> verify(@Valid @RequestBody VerifyPaymentRequest req,Authentication auth){return ApiResponse.ok(service.verifyPayment(req,auth.getName()));}
 @GetMapping("/wallet") public ApiResponse<WalletResponse> wallet(Authentication auth){return ApiResponse.ok(service.wallet(auth.getName()));}
 @PostMapping("/withdrawals") public ApiResponse<WithdrawalResponse> withdraw(@Valid @RequestBody WithdrawalRequest req,Authentication auth){return ApiResponse.ok(service.withdraw(req,auth.getName()));}
 @GetMapping("/withdrawals/my") public ApiResponse<?> myWithdrawals(Authentication auth){return ApiResponse.ok(service.myWithdrawals(auth.getName()));}
 @PostMapping("/payout-account/bank") public ApiResponse<?> bank(@Valid @RequestBody PayoutAccountRequest req,Authentication auth){return ApiResponse.ok(service.registerBank(req,auth.getName()));}
 @PostMapping("/qr/{billId}") public ApiResponse<Map> qr(@PathVariable Long billId,Authentication auth){return ApiResponse.ok(service.createQr(billId,auth.getName()));}
}

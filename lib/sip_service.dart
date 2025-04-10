import 'package:flutter_pjsip/flutter_pjsip.dart';

class SipService {
  final FlutterPjsip _pjsip = FlutterPjsip();

  Future<void> initialize() async {
    await _pjsip.init(
      stunServer: 'stun.l.google.com',
      enableVideo: false,
    );

    _pjsip.setCallStateChangedListener((call) {
      print('[SIP] Call state changed: ${call.state}');
    });

    _pjsip.setRegistrationStateChangedListener((state) {
      print('[SIP] Registration state: $state');
    });

    _pjsip.setLogLevel(5); // optional
  }

  Future<void> registerAccount({
    required String username,
    required String password,
    required String domain,
  }) async {
    await _pjsip.registerAccount(
      username: username,
      password: password,
      domain: domain,
      port: 5060,
      transport: 'UDP',
    );
  }

  Future<void> answerCall(int callId) async {
    await _pjsip.answerCall(callId);
  }

  Future<void> hangUpCall(int callId) async {
    await _pjsip.hangUpCall(callId);
  }

  Future<void> dispose() async {
    await _pjsip.deinit();
  }
}
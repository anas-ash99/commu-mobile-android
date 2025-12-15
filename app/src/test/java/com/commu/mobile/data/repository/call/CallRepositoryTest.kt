package com.commu.mobile.data.repository.call

import com.commu.mobile.data.db.dao.CallDao
import com.commu.mobile.data.network.CallApi
import com.commu.mobile.model.Call
import com.commu.mobile.model.CallWithToken
import com.commu.mobile.model.EndCallRequest
import com.commu.mobile.model.UpdateCallStatusRequest
import com.commu.mobile.model.network.AgoraTokenRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID

class CallRepositoryTest {

    private val callDao: CallDao = mockk(relaxed = true)
    private val callApi: CallApi = mockk(relaxed = true)
    private val callRepository = CallRepoImpl(callDao, callApi)

    @Test
    fun `requestCall creates call via api and saves locally`() = runTest {
        val call = Call(id = "call1", callerId = "user1", receiverId = "user2", status = "dialing", startedAt = "0")
        val tokenRequest = AgoraTokenRequest(token = "token", channelName = "channel")
        // Corrected: use CallWithToken
        val response = CallWithToken(call = call, tokenRequest = tokenRequest)

        coEvery { callApi.createCall(call) } returns response

        val result = callRepository.requestCall(call)

        assertTrue(result.isSuccess)
        assertEquals(tokenRequest, callRepository.agoraToken.value)
        coVerify { callApi.createCall(call) }
        coVerify { callDao.saveCall(call) }
    }

    @Test
    fun `endCall saves locally and notifies backend if requested`() = runTest {
        val call = Call(
            id = "call1",
            callerId = "user1",
            receiverId = "user2",
            status = "ended",
            startedAt = "1000",
            endedAt = "2000"
        )
        // EndCallRequest expects strings, so validation should pass if types match
        val endCallRequest = EndCallRequest(call.id, call.endedAt!!, call.startedAt!!)
        
        callRepository.endCall(call, sendToBackend = true)

        coVerify { callDao.saveCall(call) }
        coVerify { callApi.endCall(endCallRequest) }
    }
}

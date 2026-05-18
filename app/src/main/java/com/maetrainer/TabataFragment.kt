package com.maetrainer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.maetrainer.databinding.FragmentTabataBinding

class TabataFragment : Fragment() {

    private var _binding: FragmentTabataBinding? = null
    private val binding get() = _binding!!

    private val handler = Handler(Looper.getMainLooper())
    private val sound   = SoundPlayer()

    enum class Phase { IDLE, WORK, REST, COMPLETE }

    private var phase        = Phase.IDLE
    private var workSecs     = 20
    private var restSecs     = 10
    private var totalRounds  = 6
    private var currentRound = 0
    private var timeLeft     = 0
    private var isRunning    = false

    private val ticker = object : Runnable {
        override fun run() {
            if (timeLeft > 0) {
                timeLeft--
                updateDisplay()
                handler.postDelayed(this, 1000)
            } else {
                advancePhase()
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTabataBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnStart.setOnClickListener { toggleStart() }
        binding.btnReset.setOnClickListener { reset() }

        binding.btnWorkMinus.setOnClickListener  { workSecs    = maxOf(5,  workSecs    - 5); binding.tvWork.text   = workSecs.toString() }
        binding.btnWorkPlus.setOnClickListener   { workSecs    = minOf(300, workSecs   + 5); binding.tvWork.text   = workSecs.toString() }
        binding.btnRestMinus.setOnClickListener  { restSecs    = maxOf(5,  restSecs    - 5); binding.tvRest.text   = restSecs.toString() }
        binding.btnRestPlus.setOnClickListener   { restSecs    = minOf(300, restSecs   + 5); binding.tvRest.text   = restSecs.toString() }
        binding.btnRoundsMinus.setOnClickListener { totalRounds = maxOf(1, totalRounds - 1); binding.tvRounds.text = totalRounds.toString(); refreshRoundLabel() }
        binding.btnRoundsPlus.setOnClickListener  { totalRounds = minOf(20, totalRounds + 1); binding.tvRounds.text = totalRounds.toString(); refreshRoundLabel() }

        updateDisplay()
    }

    private fun toggleStart() {
        if (phase == Phase.COMPLETE) { reset(); return }
        if (!isRunning) {
            if (phase == Phase.IDLE) {
                phase        = Phase.WORK
                currentRound = 1
                timeLeft     = workSecs
                sound.playWork()
            }
            isRunning = true
            binding.btnStart.text = "PAUSAR"
            binding.configSection.visibility = View.GONE
            handler.post(ticker)
        } else {
            isRunning = false
            handler.removeCallbacks(ticker)
            binding.btnStart.text = "REANUDAR"
        }
    }

    private fun advancePhase() {
        when (phase) {
            Phase.WORK -> {
                if (currentRound >= totalRounds) {
                    phase     = Phase.COMPLETE
                    isRunning = false
                    sound.playComplete()
                    binding.btnStart.text = "INICIAR"
                    binding.configSection.visibility = View.VISIBLE
                    updateDisplay()
                } else {
                    phase    = Phase.REST
                    timeLeft = restSecs
                    sound.playRest()
                    updateDisplay()
                    handler.postDelayed(ticker, 1000)
                }
            }
            Phase.REST -> {
                currentRound++
                phase    = Phase.WORK
                timeLeft = workSecs
                sound.playWork()
                updateDisplay()
                handler.postDelayed(ticker, 1000)
            }
            else -> {}
        }
    }

    private fun reset() {
        handler.removeCallbacks(ticker)
        phase        = Phase.IDLE
        isRunning    = false
        currentRound = 0
        timeLeft     = 0
        binding.btnStart.text = "INICIAR"
        binding.configSection.visibility = View.VISIBLE
        updateDisplay()
    }

    private fun updateDisplay() {
        when (phase) {
            Phase.IDLE -> {
                binding.tvPhase.text = "LISTO"
                binding.tvPhase.setBackgroundColor(0xFF263238.toInt())
                binding.tvCountdown.text = "--"
                binding.tvRound.text = "Ronda 0 / $totalRounds"
            }
            Phase.WORK -> {
                binding.tvPhase.text = "TRABAJO"
                binding.tvPhase.setBackgroundColor(0xFFB71C1C.toInt())
                binding.tvCountdown.text = timeLeft.toString()
                binding.tvRound.text = "Ronda $currentRound / $totalRounds"
            }
            Phase.REST -> {
                binding.tvPhase.text = "DESCANSO"
                binding.tvPhase.setBackgroundColor(0xFF1565C0.toInt())
                binding.tvCountdown.text = timeLeft.toString()
                binding.tvRound.text = "Ronda $currentRound / $totalRounds"
            }
            Phase.COMPLETE -> {
                binding.tvPhase.text = "COMPLETADO"
                binding.tvPhase.setBackgroundColor(0xFF2E7D32.toInt())
                binding.tvCountdown.text = "OK"
                binding.tvRound.text = "$totalRounds / $totalRounds rondas"
            }
        }
    }

    private fun refreshRoundLabel() {
        if (phase == Phase.IDLE) binding.tvRound.text = "Ronda 0 / $totalRounds"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(ticker)
        _binding = null
    }
}



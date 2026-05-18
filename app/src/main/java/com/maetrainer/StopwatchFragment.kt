package com.maetrainer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tabatatimer.databinding.FragmentStopwatchBinding
import com.tabatatimer.databinding.ItemLapBinding

class StopwatchFragment : Fragment() {

    private var _binding: FragmentStopwatchBinding? = null
    private val binding get() = _binding!!

    private val handler     = Handler(Looper.getMainLooper())
    private var isRunning   = false
    private var startTime   = 0L
    private var elapsedBase = 0L
    private val laps        = mutableListOf<Long>()
    private lateinit var lapAdapter: LapAdapter

    private val ticker = object : Runnable {
        override fun run() {
            binding.tvStopwatch.text = fmt(elapsedBase + SystemClock.elapsedRealtime() - startTime)
            handler.postDelayed(this, 30)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStopwatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        lapAdapter = LapAdapter()
        binding.rvLaps.layoutManager = LinearLayoutManager(requireContext())
        binding.rvLaps.adapter = lapAdapter

        binding.btnSwStart.setOnClickListener { toggleStart() }
        binding.btnSwLap.setOnClickListener   { recordLap() }
        binding.btnSwReset.setOnClickListener { resetSw() }
    }

    private fun toggleStart() {
        if (!isRunning) {
            startTime = SystemClock.elapsedRealtime()
            isRunning = true
            binding.btnSwStart.text = "PAUSAR"
            binding.btnSwLap.isEnabled = true
            handler.post(ticker)
        } else {
            elapsedBase += SystemClock.elapsedRealtime() - startTime
            isRunning = false
            handler.removeCallbacks(ticker)
            binding.btnSwStart.text = "REANUDAR"
        }
    }

    private fun recordLap() {
        laps.add(elapsedBase + SystemClock.elapsedRealtime() - startTime)
        lapAdapter.notifyItemInserted(0)
        binding.rvLaps.scrollToPosition(0)
    }

    private fun resetSw() {
        handler.removeCallbacks(ticker)
        isRunning   = false
        elapsedBase = 0L
        laps.clear()
        lapAdapter.notifyDataSetChanged()
        binding.tvStopwatch.text = "00:00.00"
        binding.btnSwStart.text = "INICIAR"
        binding.btnSwLap.isEnabled = false
    }

    private fun fmt(ms: Long): String {
        val m  = ms / 60000
        val s  = (ms % 60000) / 1000
        val cs = (ms % 1000) / 10
        return "%02d:%02d.%02d".format(m, s, cs)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(ticker)
        _binding = null
    }

    inner class LapAdapter : RecyclerView.Adapter<LapAdapter.LH>() {
        inner class LH(val b: ItemLapBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
            LH(ItemLapBinding.inflate(LayoutInflater.from(parent.context), parent, false))

        override fun getItemCount() = laps.size

        override fun onBindViewHolder(holder: LH, position: Int) {
            val idx     = laps.size - 1 - position
            val total   = laps[idx]
            val partial = if (idx == 0) total else total - laps[idx - 1]
            holder.b.tvLapNum.text   = "${idx + 1}"
            holder.b.tvLapTime.text  = fmt(partial)
            holder.b.tvLapTotal.text = fmt(total)
        }
    }
}

